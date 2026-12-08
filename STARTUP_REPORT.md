# Startup, Login & Branding Verification Report

## 1. Environment & Startup
- **Branch**: `fix/startup-login-branding`
- **Backend**: Started cleanly on `http://localhost:8080` with profiles `dev,seed-demo` against a fresh H2 database (`V1`–`V11` Flyway migrations applied cleanly from zero).
- **Frontend**: Started cleanly on `http://localhost:5173` (Vite v5.4.21, 229ms) after clearing `node_modules/.vite` and `dist`.

## 2. Login & Role Verification (`./scripts/smoke-test.sh`)
- `faculty_cse` (`Admin@123`): `POST /api/v1/auth/login` → 200; `/staff/dashboard`, `/staff/absences`, `/staff/weak-students`, `/analytics/staff`, `/staff/suite/profile`, `/staff/suite/subjects/1/co-attainment` → all **200 OK**.
- `stu_1DM24CS001` (`Student@123`): `POST /api/v1/auth/login` → 200; `/student/bunk-calculator?whatIfSkip=2`, `/student/polls` → all **200 OK**.
- `admin` (`Admin@123`): `POST /api/v1/auth/login` → 200; `/analytics/admin` → **200 OK**.

## 3. Branding Verification
- `GET /api/v1/tenant/config?slug=die` returns `"name": "The National Institute of Engineering, Mysuru"`.
- Built frontend (`frontend/dist/`) contains **0 hits** for `"Demo Institute of Engineering"`.
