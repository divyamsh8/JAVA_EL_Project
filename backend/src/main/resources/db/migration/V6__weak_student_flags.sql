-- Phase 4: Weak-Student Detection & Counseling Flags

CREATE TABLE weak_student_flags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NULL,
    reason VARCHAR(255) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    counseled BOOLEAN NOT NULL DEFAULT FALSE,
    counseling_note TEXT,
    flagged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wsf_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_wsf_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_wsf_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);
CREATE INDEX idx_wsf_tenant_student ON weak_student_flags(tenant_id, student_id);
