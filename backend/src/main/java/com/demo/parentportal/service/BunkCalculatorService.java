package com.demo.parentportal.service;

import com.demo.parentportal.dto.AttendanceDTO;
import com.demo.parentportal.entity.*;
import com.demo.parentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BunkCalculatorService {

    private final ParentPortalService parentPortalService;
    private final RulesConfigRepository rulesConfigRepository;
    private final BunkPollRepository bunkPollRepository;
    private final BunkVoteRepository bunkVoteRepository;
    private final SubjectRepository subjectRepository;
    private final ClassCancellationRepository classCancellationRepository;
    private final SseNotificationService sseNotificationService;

    @Transactional(readOnly = true)
    public Map<String, Object> calculate(Student student, int whatIfSkip) {
        double threshold = rulesConfigRepository.findByTenantId(student.getTenantId())
                .map(rc -> rc.getShortageThreshold() != null ? rc.getShortageThreshold().doubleValue() : 75.0)
                .orElse(75.0);
        double t = threshold / 100.0;

        AttendanceDTO attDto = parentPortalService.getAttendance(student.getId(), null);
        List<Map<String, Object>> subjects = new ArrayList<>();

        for (AttendanceDTO.SubjectAttendance sa : attDto.getSubjects()) {
            int held = sa.getTotalClasses();
            int attended = sa.getAttendedClasses();
            double currentPct = held > 0 ? Math.round((attended * 1000.0 / held)) / 10.0 : 100.0;

            int safeToSkip = 0;
            int mustAttend = 0;
            if (held > 0) {
                if (currentPct >= threshold) {
                    safeToSkip = (int) Math.floor((attended - t * held) / t);
                    if (safeToSkip < 0) safeToSkip = 0;
                } else {
                    mustAttend = (int) Math.ceil((t * held - attended) / (1.0 - t));
                    if (mustAttend < 0) mustAttend = 0;
                }
            }

            int newHeld = held + Math.max(0, whatIfSkip);
            double whatIfPct = newHeld > 0 ? Math.round((attended * 1000.0 / newHeld)) / 10.0 : 100.0;
            int safeScore = (int) Math.min(100, Math.max(0, Math.round(currentPct)));

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("subjectId", sa.getSubjectId());
            m.put("subjectCode", sa.getSubjectCode());
            m.put("subjectTitle", sa.getSubjectTitle());
            m.put("classesHeld", held);
            m.put("classesAttended", attended);
            m.put("currentPct", currentPct);
            m.put("safeToSkip", safeToSkip);
            m.put("mustAttendToRecover", mustAttend);
            m.put("whatIfPct", whatIfPct);
            m.put("dropsBelowThreshold", whatIfPct < threshold);
            m.put("safeScore", safeScore);
            subjects.add(m);
        }

        return Map.of(
                "threshold", threshold,
                "whatIfSkip", whatIfSkip,
                "subjects", subjects
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPolls(Student student) {
        return bunkPollRepository.findByTenantIdOrderByCreatedAtDesc(student.getTenantId()).stream()
                .map(p -> toPollMap(p, student))
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPoll(Student student, Long subjectId, String question, LocalDate targetDate) {
        if (question == null || question.trim().length() < 5 || question.length() > 200) {
            throw new IllegalArgumentException("Poll question must be 5-200 characters");
        }
        long todayCount = bunkPollRepository.countByCreatorStudentIdAndCreatedAtAfter(
                student.getId(), LocalDate.now().atStartOfDay());
        if (todayCount >= 3) {
            throw new IllegalStateException("Daily poll limit (3 per day) reached");
        }
        if (classCancellationRepository.existsByTenantIdAndSubjectIdAndClassDateAndStatus(
                student.getTenantId(), subjectId, targetDate, "CANCELLED")) {
            throw new IllegalStateException("This class is already cancelled on " + targetDate);
        }

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        BunkPoll poll = bunkPollRepository.save(BunkPoll.builder()
                .tenantId(student.getTenantId())
                .creatorStudent(student)
                .subject(subject)
                .section("A")
                .question(question.trim())
                .targetDate(targetDate)
                .deadline(targetDate.atTime(23, 59))
                .status("OPEN")
                .build());

        sseNotificationService.sendNotification(student.getTenantId(), null,
                "New Class Poll: " + subject.getCode(),
                student.getFirstName() + " asked: " + poll.getQuestion(), "BUNK_POLL");

        return toPollMap(poll, student);
    }

    @Transactional
    public Map<String, Object> votePoll(Student student, Long pollId, String vote) {
        BunkPoll poll = bunkPollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));
        if (!poll.getTenantId().equals(student.getTenantId())) {
            throw new AccessDeniedException("Cross-tenant access denied");
        }
        if (bunkVoteRepository.existsByPollIdAndStudentId(pollId, student.getId())) {
            throw new IllegalStateException("You have already voted in this poll");
        }
        String v = vote.toUpperCase();
        if (!List.of("YES", "NO", "MAYBE").contains(v)) {
            throw new IllegalArgumentException("Vote must be YES, NO, or MAYBE");
        }

        bunkVoteRepository.save(BunkVote.builder()
                .poll(poll)
                .student(student)
                .vote(v)
                .build());

        return toPollMap(poll, student);
    }

    private Map<String, Object> toPollMap(BunkPoll p, Student viewer) {
        List<BunkVote> votes = bunkVoteRepository.findByPollId(p.getId());
        long yes = votes.stream().filter(v -> "YES".equals(v.getVote())).count();
        long no = votes.stream().filter(v -> "NO".equals(v.getVote())).count();
        long maybe = votes.stream().filter(v -> "MAYBE".equals(v.getVote())).count();
        boolean hasVoted = votes.stream().anyMatch(v -> v.getStudent().getId().equals(viewer.getId()));

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("subjectCode", p.getSubject().getCode());
        m.put("subjectTitle", p.getSubject().getTitle());
        m.put("creatorName", p.getCreatorStudent().getFirstName() + " " + p.getCreatorStudent().getLastName());
        m.put("question", p.getQuestion());
        m.put("targetDate", p.getTargetDate().toString());
        m.put("status", p.getStatus());
        m.put("yesCount", yes);
        m.put("noCount", no);
        m.put("maybeCount", maybe);
        m.put("totalVotes", votes.size());
        m.put("hasVoted", hasVoted);
        return m;
    }
}
