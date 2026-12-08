package com.demo.parentportal.repository;

import com.demo.parentportal.entity.ClassCancellation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ClassCancellationRepository extends JpaRepository<ClassCancellation, Long> {
    List<ClassCancellation> findByTenantIdAndSubjectIdOrderByClassDateDesc(Long tenantId, Long subjectId);
    boolean existsByTenantIdAndSubjectIdAndClassDateAndStatus(Long tenantId, Long subjectId, LocalDate classDate, String status);
    List<ClassCancellation> findByTenantIdAndClassDate(Long tenantId, LocalDate classDate);
}
