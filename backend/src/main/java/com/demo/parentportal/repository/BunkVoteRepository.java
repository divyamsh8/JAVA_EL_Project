package com.demo.parentportal.repository;

import com.demo.parentportal.entity.BunkVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BunkVoteRepository extends JpaRepository<BunkVote, Long> {
    List<BunkVote> findByPollId(Long pollId);
    boolean existsByPollIdAndStudentId(Long pollId, Long studentId);
}
