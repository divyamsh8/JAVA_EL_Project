package com.demo.parentportal.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "weak_student_flags")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WeakStudentFlag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String severity = "MEDIUM";

    @Column(nullable = false)
    @Builder.Default
    private Boolean counseled = false;

    @Column(name = "counseling_note", columnDefinition = "TEXT")
    private String counselingNote;

    @Column(name = "flagged_at")
    private LocalDateTime flaggedAt;

    @PrePersist
    protected void onCreate() {
        if (flaggedAt == null) flaggedAt = LocalDateTime.now();
    }
}
