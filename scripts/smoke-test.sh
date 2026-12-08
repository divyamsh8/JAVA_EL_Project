#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080/api/v1}"

login() {
  local user="$1"
  local pass="$2"
  curl -sf -X POST "$BASE_URL/auth/login" \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"$user\",\"password\":\"$pass\",\"tenantSlug\":\"die\"}" \
    | python3 -c "import sys,json; print(json.load(sys.stdin)['token'])"
}

check_get() {
  local token="$1"
  local path="$2"
  local code
  code=$(curl -s -o /dev/null -w "%{http_code}" -H "Authorization: Bearer $token" "$BASE_URL$path")
  if [[ "$code" != "200" ]]; then
    echo "FAIL: GET $path returned $code"
    exit 1
  fi
  echo "OK:   GET $path -> 200"
}

echo "=== Smoke Test: Staff (faculty_cse) ==="
FAC_TOKEN=$(login "faculty_cse" "Admin@123")
check_get "$FAC_TOKEN" "/staff/dashboard"
check_get "$FAC_TOKEN" "/staff/absences"
check_get "$FAC_TOKEN" "/staff/weak-students"
check_get "$FAC_TOKEN" "/analytics/staff"
check_get "$FAC_TOKEN" "/staff/suite/profile"
check_get "$FAC_TOKEN" "/staff/suite/subjects/1/co-attainment"

echo "=== Smoke Test: Student (stu_1DM24CS001) ==="
STU_TOKEN=$(login "stu_1DM24CS001" "Student@123")
check_get "$STU_TOKEN" "/student/bunk-calculator?whatIfSkip=2"
check_get "$STU_TOKEN" "/student/polls"

echo "=== Smoke Test: Admin (admin) ==="
ADM_TOKEN=$(login "admin" "Admin@123")
check_get "$ADM_TOKEN" "/analytics/admin"

echo "ALL SMOKE TESTS PASSED!"
