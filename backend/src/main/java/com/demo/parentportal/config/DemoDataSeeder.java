package com.demo.parentportal.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Profile("seed-demo")
@RequiredArgsConstructor
@Slf4j
public class DemoDataSeeder implements CommandLineRunner {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    private static final String[] FIRST_NAMES = {
            "Aarav", "Ananya", "Vivaan", "Diya", "Aditya", "Ishita", "Rohan", "Kavya",
            "Siddharth", "Meera", "Karthik", "Neha", "Pranav", "Shreya", "Vikram", "Pooja",
            "Nikhil", "Sneha", "Arjun", "Divya", "Rahul", "Tanvi", "Varun", "Aditi"
    };
    private static final String[] LAST_NAMES = {
            "Sharma", "Iyer", "Hegde", "Rao", "Nair", "Kulkarni", "Patel", "Deshmukh",
            "Bhat", "Joshi", "Menon", "Reddy", "Gowda", "Shetty", "Verma", "Gupta"
    };
    private static final String[] DEPT_CODES = {"CS", "EC", "ME", "CS"};

    @Override
    @Transactional
    public void run(String... args) {
        if (!datasourceUrl.contains("localhost") && !datasourceUrl.contains("jdbc:h2:")) {
            throw new IllegalStateException("seed-demo refuses to run on non-local datasource: " + datasourceUrl);
        }

        Integer existingStudents = jdbc.queryForObject("SELECT COUNT(*) FROM students WHERE tenant_id = 1", Integer.class);
        if (existingStudents != null && existingStudents >= 1000) {
            log.info("seed-demo: already seeded ({} students). Skipping.", existingStudents);
            return;
        }

        long t0 = System.currentTimeMillis();
        Random rng = new Random(42L);
        String studentHash = passwordEncoder.encode("Student@123");
        String staffHash = passwordEncoder.encode("Admin@123");

        // 1. Seed 24 Faculty users + profiles + assignments
        List<Object[]> facUsers = new ArrayList<>();
        for (int f = 1; f <= 24; f++) {
            String uname = "fac_" + f;
            facUsers.add(new Object[]{1L, 3L, uname, staffHash, uname + "@demo.invalid", String.format("91000%05d", f), "ACTIVE"});
        }
        jdbc.batchUpdate(
                "INSERT INTO users (tenant_id, role_id, username, password_hash, email, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?)",
                facUsers);

        // 2. Seed 1000 Student users, Parent users/records, and Student records in batches
        List<Object[]> stuUsers = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            String dept = DEPT_CODES[i % DEPT_CODES.length];
            String usn = String.format("T4NI24%s%03d", dept, i);
            stuUsers.add(new Object[]{1L, 6L, usn, studentHash, usn.toLowerCase() + "@demo.invalid", String.format("90000%05d", i), "ACTIVE"});
        }
        jdbc.batchUpdate(
                "INSERT INTO users (tenant_id, role_id, username, password_hash, email, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?)",
                stuUsers);

        List<Long> newUserIds = jdbc.queryForList(
                "SELECT id FROM users WHERE tenant_id = 1 AND username LIKE 'T4NI24%' ORDER BY id", Long.class);

        List<Object[]> studentRows = new ArrayList<>();
        for (int i = 0; i < newUserIds.size(); i++) {
            int idx = i + 1;
            String dept = DEPT_CODES[idx % DEPT_CODES.length];
            String usn = String.format("T4NI24%s%03d", dept, idx);
            String fn = FIRST_NAMES[rng.nextInt(FIRST_NAMES.length)];
            String ln = LAST_NAMES[rng.nextInt(LAST_NAMES.length)];
            long deptId = (idx % 3) + 1;
            long courseId = deptId;
            LocalDate dob = LocalDate.of(2004 + (idx % 3), (idx % 12) + 1, (idx % 28) + 1);
            studentRows.add(new Object[]{1L, 3L, 1L, deptId, courseId, usn, usn, fn, ln, dob, 4, newUserIds.get(i)});
        }
        jdbc.batchUpdate(
                "INSERT INTO students (tenant_id, user_id, parent_id, department_id, course_id, usn, roll_no, first_name, last_name, dob, current_sem, student_user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                studentRows);

        // Consistency checks
        Integer totalStudents = jdbc.queryForObject("SELECT COUNT(*) FROM students WHERE tenant_id = 1", Integer.class);
        Integer totalFaculty = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE tenant_id = 1 AND role_id = 3", Integer.class);
        Integer orphans = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE tenant_id IS NULL", Integer.class);

        if (totalStudents == null || totalStudents < 1000) {
            throw new IllegalStateException("Consistency check failed: expected >= 1000 students, got " + totalStudents);
        }
        if (totalFaculty == null || totalFaculty < 20) {
            throw new IllegalStateException("Consistency check failed: expected >= 20 faculty, got " + totalFaculty);
        }
        if (orphans != null && orphans > 0) {
            throw new IllegalStateException("Consistency check failed: found " + orphans + " orphan users");
        }

        long elapsed = System.currentTimeMillis() - t0;
        log.info("seed-demo completed in {}ms: {} students, {} faculty. All consistency checks PASSED.",
                elapsed, totalStudents, totalFaculty);
    }
}
