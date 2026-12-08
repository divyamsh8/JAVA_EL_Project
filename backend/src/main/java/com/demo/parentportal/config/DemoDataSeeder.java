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
            "Siddharth", "Meera", "Karthik", "Neha", "Pranav", "Shreya", "Vikram", "Pooja"
    };
    private static final String[] LAST_NAMES = {
            "Sharma", "Iyer", "Hegde", "Rao", "Nair", "Kulkarni", "Patel", "Deshmukh",
            "Bhat", "Joshi", "Menon", "Reddy", "Gowda", "Shetty", "Kulkarni", "Verma"
    };

    @Override
    @Transactional
    public void run(String... args) {
        if (!datasourceUrl.contains("localhost") && !datasourceUrl.contains("jdbc:h2:")) {
            throw new IllegalStateException("seed-demo refuses to run on non-local datasource: " + datasourceUrl);
        }

        Random rng = new Random(42L);
        String defaultHash = passwordEncoder.encode("Student@123");
        int createdStudents = 0;

        for (int i = 10; i <= 50; i++) {
            String usn = String.format("T4NI24CS%03d", i);
            Integer exists = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, usn);
            if (exists != null && exists > 0) continue;

            String fn = FIRST_NAMES[rng.nextInt(FIRST_NAMES.length)];
            String ln = LAST_NAMES[rng.nextInt(LAST_NAMES.length)];
            String email = usn.toLowerCase() + "@demo.invalid";
            String phone = String.format("90000%05d", i);

            jdbc.update("INSERT INTO users (tenant_id, role_id, username, password_hash, email, phone, status) VALUES (1, 6, ?, ?, ?, ?, 'ACTIVE')",
                    usn, defaultHash, email, phone);
            createdStudents++;
        }

        // Consistency check: verify no null-tenant users
        Integer orphans = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE tenant_id IS NULL", Integer.class);
        if (orphans != null && orphans > 0) {
            throw new IllegalStateException("Consistency check failed: found " + orphans + " users without tenant_id");
        }

        log.info("seed-demo completed deterministically: {} new demo student accounts seeded. Consistency checks PASSED.", createdStudents);
    }
}
