# Verification Baseline (`fix/verification-hardening`)

- **Standardized Ports**: Backend `8080`, Frontend `5173` (`strictPort: true`, proxy target `http://localhost:8080`).
- **Flyway Migrations Applied**: `V1` through `V11`.
- **Seed Counts (`seed-demo`)**: `1,044` students, `25` faculty.
- **Independent API Finding (Phase 0)**:
  - `GET /api/v1/tenant/config?slug=die` returned `name: "The National Institute of Engineering, Mysuru"`, **BUT** `welcomeText` still contained `"Demo Institute of Engineering"` (stored in `tenant_settings.welcome_text`). Fixed in `V12__rebrand_tenant_settings_nie.sql`.
