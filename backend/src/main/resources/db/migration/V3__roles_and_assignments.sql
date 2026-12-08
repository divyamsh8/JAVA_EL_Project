-- Phase 1: New Roles (PROCTOR, STUDENT), Student User Link, Faculty & Proctor Assignments, New Feature Modules

-- 1. Add new roles
INSERT INTO roles (id, tenant_id, name, description) VALUES
(5, NULL, 'ROLE_PROCTOR', 'Faculty Proctor / Academic Mentor'),
(6, NULL, 'ROLE_STUDENT', 'Student Portal Account');

-- 2. Add optional student_user_id on students for direct student login (preserving user_id for parent login)
ALTER TABLE students ADD COLUMN student_user_id BIGINT NULL;
ALTER TABLE students ADD CONSTRAINT fk_students_student_user FOREIGN KEY (student_user_id) REFERENCES users(id);

-- 3. Faculty Assignments (faculty <-> subject <-> term <-> section)
CREATE TABLE faculty_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    faculty_user_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    term_id BIGINT NOT NULL,
    section VARCHAR(20) NOT NULL DEFAULT 'A',
    academic_year VARCHAR(20) NOT NULL DEFAULT '2025-2026',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fa_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_fa_faculty FOREIGN KEY (faculty_user_id) REFERENCES users(id),
    CONSTRAINT fk_fa_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_fa_term FOREIGN KEY (term_id) REFERENCES terms(id),
    CONSTRAINT uq_faculty_assignment UNIQUE (tenant_id, faculty_user_id, subject_id, term_id, section)
);
CREATE INDEX idx_fa_tenant_faculty ON faculty_assignments(tenant_id, faculty_user_id);
CREATE INDEX idx_fa_subject_term ON faculty_assignments(subject_id, term_id);

-- 4. Proctor Assignments (proctor <-> student)
CREATE TABLE proctor_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    proctor_user_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pa_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    CONSTRAINT fk_pa_proctor FOREIGN KEY (proctor_user_id) REFERENCES users(id),
    CONSTRAINT fk_pa_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT uq_proctor_assignment UNIQUE (tenant_id, proctor_user_id, student_id)
);
CREATE INDEX idx_pa_tenant_proctor ON proctor_assignments(tenant_id, proctor_user_id);
CREATE INDEX idx_pa_student ON proctor_assignments(student_id);

-- 5. New Module Registry entries
INSERT INTO modules (id, module_key, default_label, default_icon, default_order, default_route) VALUES
(20, 'bunk_calculator', 'Bunk Calculator', 'Calculator', 20, '/student/bunk-calculator'),
(21, 'absence_alerts', 'Absence Alerts', 'AlertTriangle', 21, '/staff/absences'),
(22, 'staff_portal', 'Staff Portal', 'Briefcase', 22, '/staff'),
(23, 'analytics', 'Analytics', 'BarChart2', 23, '/staff/analytics');

INSERT INTO tenant_modules (tenant_id, module_id, is_enabled, display_order) VALUES
(1, 20, TRUE, 20),
(1, 21, TRUE, 21),
(1, 22, TRUE, 22),
(1, 23, TRUE, 23),
(2, 20, TRUE, 20),
(2, 21, TRUE, 21),
(2, 22, TRUE, 22),
(2, 23, TRUE, 23);

-- 6. Seed Demo Users: Faculty, Proctor, and Student (password: Admin@123 for staff, Student@123 for student)
INSERT INTO users (id, tenant_id, role_id, username, password_hash, email, phone, status) VALUES
(8, 1, 3, 'faculty_cse', '$2a$10$rffM6lfbIygFBLEyertoP.1sOi94aXh0qgn68/oCaM4N1mE0vwVYK', 'faculty.cse@demo-institute.edu.in', '9845099993', 'ACTIVE'),
(9, 1, 5, 'proctor_cse', '$2a$10$rffM6lfbIygFBLEyertoP.1sOi94aXh0qgn68/oCaM4N1mE0vwVYK', 'proctor.cse@demo-institute.edu.in', '9845099994', 'ACTIVE'),
(10, 1, 6, 'stu_1DM24CS001', '$2a$10$g8wCigxsRnpxC1tEVueE5.fGX5GhEKccZ7CT128V6g8Qiu.GhmeBK', 'aarav.sharma@demo-institute.edu.in', '9845012340', 'ACTIVE'),
(11, 2, 3, 'apex_faculty', '$2a$10$rffM6lfbIygFBLEyertoP.1sOi94aXh0qgn68/oCaM4N1mE0vwVYK', 'faculty@apex-tech.edu.in', '9845088882', 'ACTIVE');

-- Link student 1 (Aarav Sharma, 1DM24CS001) to student user 10
UPDATE students SET student_user_id = 10 WHERE id = 1;

-- Assign faculty_cse (user 8) to CSE subjects (1, 2, 3) in term 1, section A
INSERT INTO faculty_assignments (tenant_id, faculty_user_id, subject_id, term_id, section, academic_year) VALUES
(1, 8, 1, 1, 'A', '2025-2026'),
(1, 8, 2, 1, 'A', '2025-2026'),
(1, 8, 3, 1, 'A', '2025-2026');

-- Assign proctor_cse (user 9) as proctor for student 1 (Aarav) and student 2 (Ananya)
INSERT INTO proctor_assignments (tenant_id, proctor_user_id, student_id) VALUES
(1, 9, 1),
(1, 9, 2);
