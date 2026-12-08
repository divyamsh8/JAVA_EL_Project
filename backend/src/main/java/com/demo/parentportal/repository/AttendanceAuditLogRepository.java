package com.demo.parentportal.repository;

import com.demo.parentportal.entity.AttendanceAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AttendanceAuditLogRepository extends JpaRepository<AttendanceAuditLog, Long> {
    List<AttendanceAuditLog> findByTenantIdAndSubjectIdOrderByChangedAtDesc(Long tenantId, Long subjectId);
    List<AttendanceAuditLog> findByTenantIdOrderByChangedAtDesc(Long tenantId);
}
