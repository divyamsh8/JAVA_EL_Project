package com.demo.parentportal.repository;

import com.demo.parentportal.entity.ProctorAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProctorAssignmentRepository extends JpaRepository<ProctorAssignment, Long> {
    List<ProctorAssignment> findByTenantIdAndProctorUserId(Long tenantId, Long proctorUserId);
    List<ProctorAssignment> findByTenantIdAndStudentId(Long tenantId, Long studentId);
    boolean existsByTenantIdAndProctorUserIdAndStudentId(Long tenantId, Long proctorUserId, Long studentId);
    List<ProctorAssignment> findByTenantId(Long tenantId);
}
