# Performance Baseline

Measured on `2026-12-08` before Phase 1–8 changes.

## 1. Backend API Latency (Localhost, 20 requests each)
| Endpoint | p50 (ms) | p95 (ms) | Min (ms) | Max (ms) |
|---|---|---|---|---|
| `GET /api/v1/tenant/config?tenant=die` | 7.6 | 59.5 | 5.6 | 59.5 |
| `GET /api/v1/public/notices?tenant=die` | 2.5 | 5.6 | 2.0 | 5.6 |

## 2. Frontend Bundle Size (`npm run build`)
- `dist/assets/index-DuRT6DA8.js`: **895.52 kB** (gzip: **255.58 kB**) — single monolithic JS chunk (warning > 500 kB).
- `dist/assets/index-B7NwRV3s.css`: **236.57 kB** (gzip: **32.58 kB**)
- `dist/index.html`: **0.61 kB**
- Total PWA precache: **1109.97 KiB** (5 entries)

## 3. Baseline Test Suite
- Backend (`mvn -o test`): **15/15 passing** (0 failures, 0 errors, ~8.7s).
- Frontend (`tsc && vite build`): **0 TypeScript errors**, built in 2.98s.

## 4. Optimization Targets
- API p95 < 300ms for all dashboard & analytics endpoints.
- Interactions < 100ms (optimistic updates for attendance & poll votes).
- Code-split frontend routes and lazy-load Recharts/3D so initial JS chunk is well under 500 kB.
