-- Phase 6: Bunk Calculator & Class Polls

ALTER TABLE tenant_settings ADD COLUMN bunk_polls_enabled BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE bunk_polls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    creator_student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    section VARCHAR(20) NOT NULL DEFAULT 'A',
    question VARCHAR(255) NOT NULL,
    target_date DATE NOT NULL,
    deadline TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bp_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_bp_student FOREIGN KEY (creator_student_id) REFERENCES students(id),
    CONSTRAINT fk_bp_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);
CREATE INDEX idx_bp_tenant_status ON bunk_polls(tenant_id, status);

CREATE TABLE bunk_votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    poll_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    vote VARCHAR(10) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bv_poll FOREIGN KEY (poll_id) REFERENCES bunk_polls(id) ON DELETE CASCADE,
    CONSTRAINT fk_bv_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT uq_bunk_vote UNIQUE (poll_id, student_id)
);
