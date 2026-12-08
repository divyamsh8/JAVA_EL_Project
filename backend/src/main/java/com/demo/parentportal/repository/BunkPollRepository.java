package com.demo.parentportal.repository;

import com.demo.parentportal.entity.BunkPoll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BunkPollRepository extends JpaRepository<BunkPoll, Long> {
    List<BunkPoll> findByTenantIdOrderByCreatedAtDesc(Long tenantId);
    long countByCreatorStudentIdAndCreatedAtAfter(Long creatorStudentId, LocalDateTime after);
}
