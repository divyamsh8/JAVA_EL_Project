# Branding Audit

## 1. Placeholder Occurrences Found
| Location | Current Value | Action |
|---|---|---|
| `backend/src/main/resources/db/migration/V2__seed.sql` | `Demo Institute of Engineering` (Tenant 1) | Overridden via `V11__rebrand_nie_mysuru.sql` (additive) |
| `frontend/index.html` | `<title>Demo Institute of Engineering - Parent Portal</title>` | Updated to `NIE Mysuru - Parent & Academic Portal (DEMO)` |
| `frontend/src/components/Header.tsx` | Fallback `'Demo Institute of Engineering'` | Reads `tenantConfig?.name` with neutral `'Institutional Portal'` fallback |
| `frontend/src/components/Footer.tsx` | Hardcoded `'Demo Institute of Engineering'` | Reads `tenantConfig?.name` + required disclaimer |
| `frontend/src/pages/LoginPage.tsx` | Fallback `'Demo Institute of Engineering'` | Reads `tenantConfig?.name` |
| `README.md` | `Demo Institute of Engineering` | Updated to NIE Mysuru (Demo) |

## 2. Public Factual Sources (`https://nie.ac.in`)
- **Full Name**: The National Institute of Engineering, Mysuru (`https://www.nie.ac.in`)
- **Short Name**: NIE Mysuru
- **South Campus (Main)**: Manandavadi Road, Mysuru, Karnataka – 570008 (`https://www.nie.ac.in`)
- **North Campus**: No. 50 (Part), Koorgalli Village, Hootagalli Industrial Area, Mysuru, Karnataka – 570018
- **Public Contact**: `+91 821-4004900`, `principal@nie.ac.in` (`https://www.nie.ac.in`)
- **Affiliation / Accreditation**: Autonomous Institution, Affiliated to VTU Belagavi, Approved by AICTE (`https://www.nie.ac.in`)
- **Departments**: CSE, CSE-AI&ML, ISE, ECE, EEE, Mechanical, Civil, IPE, MCA
