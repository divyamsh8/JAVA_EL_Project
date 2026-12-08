package com.demo.parentportal.repository;

import com.demo.parentportal.entity.ClassUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassUpdateRepository extends JpaRepository<ClassUpdate, Long> {
    List<ClassUpdate> findByTenantIdAndSubjectIdOrderByCreatedAtDesc(Long tenantId, Long subjectId);
}
