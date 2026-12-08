-- Phase 2: Staff Attendance Audit, Marks Audit, Class Updates & Cancellations

ALTER TABLE tenant_settings ADD COLUMN edit_window_hours INT NOT NULL DEFAULT 48;

CREATE TABLE attendance_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    attendance_id BIGINT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    changed_by_user_id BIGINT NOT NULL,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    reason VARCHAR(255),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aal_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_aal_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_aal_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_aal_user FOREIGN KEY (changed_by_user_id) REFERENCES users(id)
);
CREATE INDEX idx_aal_tenant_student ON attendance_audit_logs(tenant_id, student_id);

CREATE TABLE marks_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    internal_mark_id BIGINT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    changed_by_user_id BIGINT NOT NULL,
    component_name VARCHAR(50),
    old_marks DECIMAL(6,2),
    new_marks DECIMAL(6,2),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mal_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_mal_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_mal_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_mal_user FOREIGN KEY (changed_by_user_id) REFERENCES users(id)
);
CREATE INDEX idx_mal_tenant_student ON marks_audit_logs(tenant_id, student_id);

CREATE TABLE class_updates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    update_type VARCHAR(30) NOT NULL DEFAULT 'NOTE',
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cu_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_cu_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_cu_faculty FOREIGN KEY (faculty_user_id) REFERENCES users(id)
);
CREATE INDEX idx_cu_subject ON class_updates(tenant_id, subject_id);

CREATE TABLE class_cancellations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    class_date DATE NOT NULL,
    period_slot VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'CANCELLED',
    reason VARCHAR(255) NOT NULL,
    rescheduled_date DATE NULL,
    rescheduled_slot VARCHAR(50) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cc_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_cc_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_cc_faculty FOREIGN KEY (faculty_user_id) REFERENCES users(id)
);
CREATE INDEX idx_cc_subject_date ON class_cancellations(tenant_id, subject_id, class_date);
