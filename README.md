# Hospital Management System (HMS)

A complete hospital management system in **Java (Swing)** for the fictional *APU Medical Centre*, built by my team and me for the Object-Oriented Development with Java (OODJ) module at Asia Pacific University (APU).

Our goal was a full, working system that covers a patient's whole visit, not just a classroom demo, and that we could keep developing into a real product we might sell one day.

## Roles
Admin staff, doctors, nurses, medical managers and patients each get their own menu and screens. Admin staff are split into job profiles (reception, pharmacy, laboratory, radiology, accounting, security, housekeeping and more), and each profile can open only its own screens.

## Main features
- **Role-based access control:** one central check decides which screens each account may open; refused attempts are written to the audit trail
- **Patient journey:** booking, check-in, waiting, consultation, lab/imaging, prescription, billing and completion, shown as an eight-stage tracker
- **Emergency triage board:** most urgent cases first, with critical alerts
- **Vital signs:** nurses record readings, with trend charts and out-of-range flags
- **Wards and beds:** occupancy per ward, bed status and housekeeping worklist
- **Billing:** charges with grade surcharge and insurance discount
- **Doctor workload, rostering, analytical reports and audit trail**
- **Hospital assistant:** answers questions from the user's own records, and refuses medical advice
- **Three languages:** English, Chinese and Malay, plus an accessibility mode

## Engineering
- OOP: inheritance (each role extends `User`), polymorphism (menus come from `getMenuOptions()`), a generic `BaseService<T>` for CRUD
- Text-file storage only, as the assignment required
- No third-party libraries: charts drawn with Java2D, translation with `ResourceBundle`
- Automated checks for access control, data integrity and role workflows

## Screenshots
| Hospital overview | Emergency triage |
|---|---|
| ![](screenshots/01-admin-overview.png) | ![](screenshots/02-triage.png) |
| **Wards and beds** | **Vital signs** |
| ![](screenshots/03-beds.png) | ![](screenshots/04-vitals.png) |
| **Patient journey** | **Assistant in Chinese** |
| ![](screenshots/05-journey.png) | ![](screenshots/06-assistant-chinese.png) |

More in [`screenshots`](screenshots). A step-by-step demo for each role is in [`docs/DEMO-SCENARIOS.md`](docs/DEMO-SCENARIOS.md), and the access-control design is in [`docs/RBAC-CHANGES.md`](docs/RBAC-CHANGES.md).

## Team
Group project for the OODJ module at APU. Built by Fady Mohamed and teammates.

*All names and accounts in the sample data are fictional.*
