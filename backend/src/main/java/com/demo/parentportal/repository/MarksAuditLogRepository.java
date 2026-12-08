package com.demo.parentportal.repository;

import com.demo.parentportal.entity.MarksAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MarksAuditLogRepository extends JpaRepository<MarksAuditLog, Long> {
    List<MarksAuditLog> findByTenantIdAndSubjectIdOrderByChangedAtDesc(Long tenantId, Long subjectId);
    List<MarksAuditLog> findByTenantIdOrderByChangedAtDesc(Long tenantId);
}
