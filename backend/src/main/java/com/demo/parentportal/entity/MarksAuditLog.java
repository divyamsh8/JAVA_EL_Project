package com.demo.parentportal.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "marks_audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MarksAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "internal_mark_id")
    private Long internalMarkId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "changed_by_user_id", nullable = false)
    private Long changedByUserId;

    @Column(name = "component_name", length = 50)
    private String componentName;

    @Column(name = "old_marks", precision = 6, scale = 2)
    private BigDecimal oldMarks;

    @Column(name = "new_marks", precision = 6, scale = 2)
    private BigDecimal newMarks;

    @Column(name = "changed_at")
    private LocalDateTime changedAt;

    @PrePersist
    protected void onCreate() {
        if (changedAt == null) changedAt = LocalDateTime.now();
    }
}
