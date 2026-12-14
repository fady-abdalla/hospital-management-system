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
- Automated checks for access control, data integrity and role workflows (415 checks in `test/`)

## Screenshots
| Hospital overview | Emergency triage |
|---|---|
| ![](screenshots/01-admin-overview.png) | ![](screenshots/02-triage.png) |
| **Wards and beds** | **Vital signs** |
| ![](screenshots/03-beds.png) | ![](screenshots/04-vitals.png) |
| **Patient journey** | **Assistant in Chinese** |
| ![](screenshots/05-journey.png) | ![](screenshots/06-assistant-chinese.png) |

More in [`screenshots`](screenshots). UML class and use case diagrams are in [`docs/diagrams`](docs/diagrams).

## Project layout
```
src/com/hms/
  Main.java        entry point
  model/           users, patients, appointments, beds, bills and other domain classes
  service/         business logic and the generic BaseService<T>
  gui/             login, main window, one panel per screen, theme
  report/          analytical reports and charts
  chatbot/         hospital assistant
  i18n/            English, Malay and Chinese text
  util/            file storage and the demo data seeder
test/com/hms/test/ automated checks
docs/diagrams/     UML diagrams
```

## How to run
Needs JDK 8 or newer. From the project folder:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
cp src/com/hms/i18n/*.properties out/com/hms/i18n/
java -cp out com.hms.util.DemoDataSeeder --force   # optional: builds a full demo dataset in ./data
java -cp out com.hms.Main
```

On first start with no data, the system creates an admin account (`admin` / `admin123`) so you can sign in.

To run the tests:

```bash
javac -encoding UTF-8 -cp out -d out-test $(find test -name "*.java")
java -cp out:out-test com.hms.test.RunAllTests
```

## Team
Group project for the OODJ module at APU. Built by Fady Mohamed and teammates.

*All names and accounts in the sample data are fictional.*
