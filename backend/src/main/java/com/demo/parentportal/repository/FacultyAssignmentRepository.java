package com.demo.parentportal.repository;

import com.demo.parentportal.entity.FacultyAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacultyAssignmentRepository extends JpaRepository<FacultyAssignment, Long> {
    List<FacultyAssignment> findByTenantIdAndFacultyUserId(Long tenantId, Long facultyUserId);
    List<FacultyAssignment> findByTenantIdAndSubjectIdAndTermId(Long tenantId, Long subjectId, Long termId);
    boolean existsByTenantIdAndFacultyUserIdAndSubjectId(Long tenantId, Long facultyUserId, Long subjectId);
    List<FacultyAssignment> findByTenantId(Long tenantId);
}
