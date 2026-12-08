-- Phase 5-9: OBE (CO/PO), Assignments, Exam Duties, Mentoring, Leave, Feedback, Message Templates

CREATE TABLE assessment_schemes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    component_name VARCHAR(50) NOT NULL,
    max_marks DECIMAL(6,2) NOT NULL,
    weightage_percent DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_as_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_as_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

CREATE TABLE course_outcomes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    co_code VARCHAR(10) NOT NULL,
    description VARCHAR(255) NOT NULL,
    target_percent DECIMAL(5,2) NOT NULL DEFAULT 60.00,
    CONSTRAINT fk_co_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_co_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

CREATE TABLE co_po_mapping (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    co_id BIGINT NOT NULL,
    po_code VARCHAR(10) NOT NULL,
    correlation_level INT NOT NULL DEFAULT 2,
    CONSTRAINT fk_cpm_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_cpm_co FOREIGN KEY (co_id) REFERENCES course_outcomes(id) ON DELETE CASCADE
);

CREATE TABLE question_paper_marks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    co_id BIGINT NOT NULL,
    test_name VARCHAR(30) NOT NULL,
    question_no VARCHAR(10) NOT NULL,
    max_marks DECIMAL(5,2) NOT NULL,
    marks_obtained DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_qpm_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_qpm_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_qpm_co FOREIGN KEY (co_id) REFERENCES course_outcomes(id) ON DELETE CASCADE
);

CREATE TABLE assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    max_marks DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_asgn_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_asgn_subject FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

CREATE TABLE assignment_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assignment_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    file_url VARCHAR(255) NOT NULL,
    marks_obtained DECIMAL(5,2) NULL,
    feedback VARCHAR(255),
    plagiarism_flag BOOLEAN NOT NULL DEFAULT FALSE,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_asub_asgn FOREIGN KEY (assignment_id) REFERENCES assignments(id) ON DELETE CASCADE,
    CONSTRAINT fk_asub_student FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE exam_duties (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    exam_name VARCHAR(100) NOT NULL,
    exam_date DATE NOT NULL,
    session_slot VARCHAR(30) NOT NULL,
    room_no VARCHAR(30) NOT NULL,
    duty_type VARCHAR(40) NOT NULL DEFAULT 'INVIGILATION',
    CONSTRAINT fk_ed_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_ed_user FOREIGN KEY (faculty_user_id) REFERENCES users(id)
);

CREATE TABLE valuation_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    total_scripts INT NOT NULL DEFAULT 30,
    evaluated_scripts INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    CONSTRAINT fk_va_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_va_user FOREIGN KEY (faculty_user_id) REFERENCES users(id),
    CONSTRAINT fk_va_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE mentor_meetings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    proctor_user_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    meeting_date DATE NOT NULL,
    agenda VARCHAR(200) NOT NULL,
    minutes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mm_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_mm_proctor FOREIGN KEY (proctor_user_id) REFERENCES users(id),
    CONSTRAINT fk_mm_student FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE parent_contact_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    proctor_user_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    contact_mode VARCHAR(30) NOT NULL DEFAULT 'PHONE',
    summary VARCHAR(255) NOT NULL,
    contacted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pcl_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_pcl_proctor FOREIGN KEY (proctor_user_id) REFERENCES users(id),
    CONSTRAINT fk_pcl_student FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE leave_balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    casual_leave INT NOT NULL DEFAULT 12,
    earned_leave INT NOT NULL DEFAULT 15,
    duty_leave INT NOT NULL DEFAULT 10,
    CONSTRAINT fk_lb_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_lb_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE faculty_leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    leave_type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(255) NOT NULL,
    substitute_faculty_id BIGINT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_HOD',
    reviewed_by_user_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_flr_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_flr_user FOREIGN KEY (faculty_user_id) REFERENCES users(id)
);

CREATE TABLE teaching_feedback_forms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    min_responses INT NOT NULL DEFAULT 3,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_tff_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_tff_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE teaching_feedback_responses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    form_id BIGINT NOT NULL,
    q1_clarity INT NOT NULL,
    q2_punctuality INT NOT NULL,
    q3_engagement INT NOT NULL,
    comment_text VARCHAR(255),
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tfr_form FOREIGN KEY (form_id) REFERENCES teaching_feedback_forms(id) ON DELETE CASCADE
);

CREATE TABLE message_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    body TEXT NOT NULL,
    CONSTRAINT fk_mt_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

-- Seed Demo Data
INSERT INTO assessment_schemes (tenant_id, subject_id, component_name, max_marks, weightage_percent) VALUES
(1, 1, 'CIE-1', 50, 30),
(1, 1, 'CIE-2', 50, 30),
(1, 1, 'Assignment', 10, 20),
(1, 1, 'Lab Record', 25, 20);

INSERT INTO course_outcomes (id, tenant_id, subject_id, co_code, description, target_percent) VALUES
(1, 1, 1, 'CO1', 'Analyze asymptotic complexity of algorithms', 60.00),
(2, 1, 1, 'CO2', 'Implement linear and non-linear data structures', 60.00);

INSERT INTO co_po_mapping (tenant_id, co_id, po_code, correlation_level) VALUES
(1, 1, 'PO1', 3),
(1, 1, 'PO2', 3),
(1, 2, 'PO1', 3),
(1, 2, 'PO3', 2);

INSERT INTO question_paper_marks (tenant_id, student_id, subject_id, co_id, test_name, question_no, max_marks, marks_obtained) VALUES
(1, 1, 1, 1, 'CIE-1', 'Q1', 10, 8.5),
(1, 1, 1, 2, 'CIE-1', 'Q2', 10, 7.0),
(1, 2, 1, 1, 'CIE-1', 'Q1', 10, 6.0),
(1, 2, 1, 2, 'CIE-1', 'Q2', 10, 5.0);

INSERT INTO assignments (id, tenant_id, subject_id, faculty_user_id, title, description, due_date, max_marks) VALUES
(1, 1, 1, 8, 'AVL Tree Implementation', 'Implement AVL tree insertions and deletions in Java', '2026-03-15', 10.00);

INSERT INTO exam_duties (tenant_id, faculty_user_id, exam_name, exam_date, session_slot, room_no, duty_type) VALUES
(1, 8, 'Even Term SEE 2026', '2026-05-18', '09:30 AM - 12:30 PM', 'LH-102', 'INVIGILATION'),
(1, 8, 'Even Term SEE 2026', '2026-05-22', '02:00 PM - 05:00 PM', 'LH-204', 'CHIEF_INVIGILATOR');

INSERT INTO valuation_assignments (tenant_id, faculty_user_id, subject_id, total_scripts, evaluated_scripts, status) VALUES
(1, 8, 1, 60, 42, 'OPEN');

INSERT INTO mentor_meetings (tenant_id, proctor_user_id, student_id, meeting_date, agenda, minutes) VALUES
(1, 9, 1, '2026-02-20', 'Mid-semester attendance & CIE review', 'Student advised to maintain >85% attendance.');

INSERT INTO leave_balances (tenant_id, user_id, casual_leave, earned_leave, duty_leave) VALUES
(1, 8, 10, 15, 8),
(1, 9, 12, 15, 10);

INSERT INTO teaching_feedback_forms (id, tenant_id, subject_id, faculty_user_id, min_responses, is_active) VALUES
(1, 1, 1, 8, 3, TRUE);

INSERT INTO teaching_feedback_responses (form_id, q1_clarity, q2_punctuality, q3_engagement, comment_text) VALUES
(1, 5, 5, 4, 'Very clear explanations of trees and graphs'),
(1, 4, 5, 5, 'Good pace and helpful examples'),
(1, 5, 4, 5, 'Great lab sessions');

INSERT INTO message_templates (tenant_id, title, body) VALUES
(1, 'Low Attendance Warning', 'Dear Parent/Student, your attendance in {subject} is below 75%. Please attend classes regularly.'),
(1, 'CIE Schedule Reminder', 'Reminder: {test} will be conducted next week. Syllabus covers Units 1-3.');
