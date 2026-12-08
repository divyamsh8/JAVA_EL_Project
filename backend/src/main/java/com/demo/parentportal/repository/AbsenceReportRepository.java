package com.demo.parentportal.repository;

import com.demo.parentportal.entity.AbsenceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AbsenceReportRepository extends JpaRepository<AbsenceReport, Long> {
    boolean existsByTenantIdAndStudentIdAndSubjectIdAndAttendanceDate(
            Long tenantId, Long studentId, Long subjectId, LocalDate attendanceDate);
    List<AbsenceReport> findByTenantIdOrderByCreatedAtDesc(Long tenantId);
    List<AbsenceReport> findByTenantIdAndStudentIdOrderByAttendanceDateDesc(Long tenantId, Long studentId);
}
