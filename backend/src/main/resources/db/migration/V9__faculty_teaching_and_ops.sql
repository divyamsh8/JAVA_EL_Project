-- Phase 1-4: Faculty Profiles, Batches, Lesson Plans, Topic Coverage, Course Files, Adjustments, Attendance Corrections

CREATE TABLE faculty_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT NOT NULL,
    designation VARCHAR(100) NOT NULL DEFAULT 'Assistant Professor',
    qualification VARCHAR(150) NOT NULL DEFAULT 'M.Tech, Ph.D',
    specialization VARCHAR(150),
    weekly_workload_hours INT NOT NULL DEFAULT 16,
    office_room VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fp_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_fp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_fp_dept FOREIGN KEY (department_id) REFERENCES departments(id)
);

CREATE TABLE class_batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    batch_name VARCHAR(30) NOT NULL,
    usn_range VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cb_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_cb_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);
CREATE INDEX idx_cb_subject ON class_batches(tenant_id, subject_id);

CREATE TABLE lesson_plan_topics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    unit_number INT NOT NULL,
    topic_title VARCHAR(200) NOT NULL,
    planned_date DATE NOT NULL,
    actual_date DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lpt_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_lpt_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);
CREATE INDEX idx_lpt_subject ON lesson_plan_topics(tenant_id, subject_id);

CREATE TABLE topic_coverage_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    session_date DATE NOT NULL,
    remarks VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tcl_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_tcl_topic FOREIGN KEY (topic_id) REFERENCES lesson_plan_topics(id) ON DELETE CASCADE,
    CONSTRAINT fk_tcl_user FOREIGN KEY (faculty_user_id) REFERENCES users(id)
);

CREATE TABLE course_files (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    uploaded_by_user_id BIGINT NOT NULL,
    doc_type VARCHAR(40) NOT NULL,
    title VARCHAR(200) NOT NULL,
    file_url VARCHAR(255) NOT NULL,
    version_no INT NOT NULL DEFAULT 1,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    approved_by_user_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cf_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_cf_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    CONSTRAINT fk_cf_user FOREIGN KEY (uploaded_by_user_id) REFERENCES users(id)
);
CREATE INDEX idx_cf_subject ON course_files(tenant_id, subject_id);

CREATE TABLE class_adjustments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    from_faculty_id BIGINT NOT NULL,
    to_faculty_id BIGINT NOT NULL,
    class_date DATE NOT NULL,
    period_slot VARCHAR(50) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ca_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_ca_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_ca_from FOREIGN KEY (from_faculty_id) REFERENCES users(id),
    CONSTRAINT fk_ca_to FOREIGN KEY (to_faculty_id) REFERENCES users(id)
);

CREATE TABLE attendance_correction_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    requested_by_user_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    requested_status VARCHAR(20) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_HOD',
    reviewed_by_user_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_acr_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_acr_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_acr_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_acr_user FOREIGN KEY (requested_by_user_id) REFERENCES users(id)
);

-- Seed Faculty Profiles
INSERT INTO faculty_profiles (tenant_id, user_id, department_id, designation, qualification, specialization, weekly_workload_hours, office_room) VALUES
(1, 8, 1, 'Associate Professor', 'M.Tech (CSE), Ph.D', 'Distributed Systems & Cloud', 16, 'CS-204'),
(1, 9, 1, 'Assistant Professor', 'M.Tech (CSE)', 'Data Structures & Algorithms', 18, 'CS-108'),
(2, 11, 4, 'Assistant Professor', 'M.Tech (AI)', 'Machine Learning', 14, 'AI-301');

-- Seed Class Batches
INSERT INTO class_batches (tenant_id, subject_id, batch_name, usn_range) VALUES
(1, 1, 'Batch B1', '1DM24CS001 - 1DM24CS030'),
(1, 1, 'Batch B2', '1DM24CS031 - 1DM24CS060');

-- Seed Lesson Plan Topics
INSERT INTO lesson_plan_topics (tenant_id, subject_id, unit_number, topic_title, planned_date, actual_date, status) VALUES
(1, 1, 1, 'Asymptotic Notation & Recurrences', '2026-02-01', '2026-02-01', 'COMPLETED'),
(1, 1, 2, 'Trees, AVL & B-Trees', '2026-02-15', '2026-02-16', 'COMPLETED'),
(1, 1, 3, 'Graph Traversals & Shortest Paths', '2026-03-01', NULL, 'PLANNED');

-- Seed Course Files
INSERT INTO course_files (tenant_id, subject_id, uploaded_by_user_id, doc_type, title, file_url, version_no, approval_status) VALUES
(1, 1, 8, 'SYLLABUS', 'BCS401 Data Structures Syllabus', '/docs/bcs401-syllabus-v1.pdf', 1, 'APPROVED'),
(1, 1, 8, 'QUESTION_PAPER', 'CIE-1 Sample Question Paper', '/docs/bcs401-cie1-sample.pdf', 1, 'PENDING');
