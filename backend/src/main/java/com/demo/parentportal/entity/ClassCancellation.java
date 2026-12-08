package com.demo.parentportal.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_cancellations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClassCancellation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "faculty_user_id", nullable = false)
    private Long facultyUserId;

    @Column(name = "class_date", nullable = false)
    private LocalDate classDate;

    @Column(name = "period_slot", length = 50)
    private String periodSlot;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "CANCELLED";

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(name = "rescheduled_date")
    private LocalDate rescheduledDate;

    @Column(name = "rescheduled_slot", length = 50)
    private String rescheduledSlot;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
