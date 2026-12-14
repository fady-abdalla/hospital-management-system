# Demonstration Scenarios

Five walkthroughs, one per role, in the order that tells the best story:
**Admin → Doctor → Nurse → Manager → Patient**.

Every username, password and record named below exists in the shipped `data/`
folder. The accounts marked *(yours)* are the ones that were already in your
project before the extension.

> **Dates look after themselves.** The clinic board is re-dated to the current
> day each time the program starts, so "today's appointments", the waiting queue
> and check-in all work whenever you run the demonstration - not only on the day
> the data was generated.

---

## 1. ADMIN — the hospital at a glance

**Log in:** `admin` / `admin123` *(yours)*

| # | Do this | You should see |
|---|---|---|
| 1 | Open **Hospital Overview** | Twelve live figures: 40 patients, 24 doctors, 10 nurses, today's clinic, waiting patients, emergency cases, pending diagnostics, free/occupied beds, outstanding billing. Two bar charts underneath. |
| 2 | Open **Manage Users** | 92 accounts across five roles. Filter to **Nurse** to show the role that was added. |
| 3 | Open **Doctor Assignments** | Every doctor tied to a department and a supervising manager. |
| 4 | Open **Ward & Beds** | Per-ward occupancy bars; wards over 85% turn red. Bed-level table beneath. |
| 5 | Open **Doctor Workload** | Appointments / completed / waiting / cancelled per doctor, with a HIGH-MEDIUM-LOW band. |
| 6 | Open **Audit Trail** | Who did what, newest first. Type a name in the filter to narrow it. |
| 7 | Top-right selector → **中文**, then → **Bahasa Melayu** | The whole shell, sidebar and page titles change language instantly; you stay on the same screen. Switch back to English. |
| 8 | Top-right **Accessibility** | Fonts and buttons enlarge, contrast increases. Press again to restore. |

---

## 2. DOCTOR — a clinical day

**Log in:** `ahmed` / `ahmed123` *(yours — Dr. Ahmed Salem, Cardiology)*

| # | Do this | You should see |
|---|---|---|
| 1 | **Dashboard** | Today's schedule and outstanding actions. |
| 2 | **My Appointments** | Today's clinic. One patient is already **IN_CONSULTATION**. |
| 3 | **Emergency Cases** | The triage board, most urgent first, with a red **CRITICAL — Immediate attention required** banner. Two critical cases are open. |
| 4 | Select a *Waiting* row → **Take This Case** | The case moves to **In Treatment** and is assigned to you. |
| 5 | **Log Assessment** | Record vitals, notes and a diagnosis; a graded bill is raised automatically. |
| 6 | **Record Vital Signs** → choose **Layla Nasser** | Four trend charts across 16 real readings, with the normal band shaded. Readings only — no diagnosis. |
| 7 | **Lab / Imaging** | Request diagnostics; completed findings are readable. |
| 8 | **Doctor Workload** | Where your load sits against the other 23 doctors. |
| 9 | **Hospital Assistant** → ask *"what are my appointments today?"* | It answers from your real bookings, naming actual patients and times. |

---

## 3. NURSE — the ward round *(the role that was added)*

**Log in:** `huda` / `huda123` — Nurse Huda Nasser, **Cardiology Ward**

| # | Do this | You should see |
|---|---|---|
| 1 | **Dashboard** | Hospital-wide operational figures. |
| 2 | **Assigned Patients** | The 15 patients occupying beds on *your* ward, each with their latest blood pressure, heart rate and temperature. |
| 3 | **Record Vital Signs** | Pick a patient, enter a reading, press **Record Reading**. Impossible values are rejected. The trend charts redraw immediately with your new point. |
| 4 | Enter a high reading, e.g. **160 / 95, HR 110, 38.4** | Saves, then shows *"Outside usual range - please review"*. It flags; it never diagnoses. |
| 5 | **Ward & Beds** | Available / Occupied / Reserved / Cleaning across every ward. |
| 6 | **Emergency Cases** | The same triage board the doctors work from. |
| 7 | **Notifications** | Your inbox; **Mark all as read** clears the badge in the top bar. |

---

## 4. MANAGER — running a department

**Log in:** `yaya` / `yaya123` *(yours — Mr. Yaya, Paediatrics)*

| # | Do this | You should see |
|---|---|---|
| 1 | **Dashboard** | Departments, rostering coverage, throughput, revenue. |
| 2 | **Hospital Overview** | The full operational picture. |
| 3 | **Departments** | All 16 of your departments, unchanged. Open **ENT** — the description now correctly describes ear, nose and throat. |
| 4 | **Doctor Roster** | The weekly rota. Patients can only book inside these shifts. |
| 5 | **Doctor Workload** | Staff workload comparison, high load in red. |
| 6 | **Ward & Beds** | Bed occupancy with high-occupancy warnings. |
| 7 | **Emergency Cases** | Live critical cases. |
| 8 | **Analytical Reports** | Revenue and clinical activity, calculated live from the records. |

---

## 5. PATIENT — the full journey

**Log in:** `layla4` / `patient123` — Layla Nasser (10 completed visits, 16 vital readings)

| # | Do this | You should see |
|---|---|---|
| 1 | **Dashboard** | Upcoming appointments, recent care, outstanding balance. |
| 2 | **My Journey** | One card per visit with an eight-stage strip — Booked → Checked In → Waiting → Consultation → Lab/Imaging → Prescription → Billing → Completed. Ticks are driven by real records, not decoration. |
| 3 | **Check In** | Pick today's appointment. A QR-style code appears. Press **Simulate Scan at Clinic**. |
| 4 | Return to **My Journey** | The visit has advanced to **Checked In**. The doctor is notified. |
| 5 | **Medical History** | Consultations, medication and diagnostic results together. |
| 6 | **Billing** | Every charge and exactly how it was calculated — base, grade surcharge, insurance discount, final. |
| 7 | **Discharge Summary** | Choose a completed visit; a printable summary is compiled from existing records only. |
| 8 | **Waiting List** | Pick a doctor and date → **Join Waiting List** → you are told your position (#1, #2…). |
| 9 | **My Caregivers** | Add a trusted contact. Note the line: caregivers never see diagnoses, results or prescriptions. |
| 10 | **Hospital Assistant** | Ask *"where are my lab results?"*, *"how much do I owe?"*, *"what are my appointments?"* — answered from **your** records. |
| 11 | Ask *"do I have diabetes?"* | It refuses and redirects you to a doctor. This is deliberate: it is a system assistant, not a medical one. |
| 12 | Switch language to **中文**, ask *"我的预约有哪些？"* | Answered in Chinese, from the same real data. |

---

## Strong closing moment

`hassan5` / `patient123` (Hassan Aziz) has **8 unpaid bills** and **9 completed
visits** — a good account for showing outstanding billing and a dense journey.

## Talking points for the panel

- **Inheritance:** `Nurse` was added by extending `User`; it inherited every existing behaviour and only added ward and shift.
- **Polymorphism:** the sidebar is built from `user.getMenuOptions()`. Five roles produce five different applications with no `if (role == ...)` in the GUI.
- **Abstraction / encapsulation:** `BaseService<T extends Identifiable>` writes the CRUD once; twelve services supply four small methods each.
- **No third-party libraries:** the charts are painted with Java2D, the QR panel is drawn by hand, translation uses `ResourceBundle` from the standard library.
