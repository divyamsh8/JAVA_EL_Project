-- Phase 3: Absence Reports & Deduplicated Alerts

CREATE TABLE absence_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    remark VARCHAR(255),
    acknowledged_by_user_id BIGINT NULL,
    escalated BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ar_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_ar_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_ar_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT uq_absence_dedup UNIQUE (tenant_id, student_id, subject_id, attendance_date)
);
CREATE INDEX idx_ar_tenant_status ON absence_reports(tenant_id, status);
