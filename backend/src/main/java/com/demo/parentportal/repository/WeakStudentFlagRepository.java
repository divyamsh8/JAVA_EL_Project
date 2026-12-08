package com.demo.parentportal.repository;

import com.demo.parentportal.entity.WeakStudentFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WeakStudentFlagRepository extends JpaRepository<WeakStudentFlag, Long> {
    List<WeakStudentFlag> findByTenantIdOrderByFlaggedAtDesc(Long tenantId);
    boolean existsByTenantIdAndStudentIdAndSubjectIdAndReason(Long tenantId, Long studentId, Long subjectId, String reason);
}
