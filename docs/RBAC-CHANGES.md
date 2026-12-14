# RBAC extension - what changed and why

Your project is intact. No class was renamed or deleted, no data file was
rewritten, and nothing that already worked was replaced. The list below is
everything that was touched or added in this round.

## The gap this round closed

The thirteen specialised accounts (`reception1`, `pharmacy1`, `labtech1`,
`cleaner1` and so on) already existed in `users.txt` as `AdminStaff`, but
`AdminStaff.getMenuOptions()` returned one fixed menu, so **every one of them
signed in to the full System Administrator menu**. There was also no
authorisation check anywhere: a screen was unreachable only because the sidebar
never built a button for it, which is navigation, not security.

## Added

| File | What it does |
|---|---|
| `model/StaffProfile.java` | The twelve administrative job profiles, each carrying its own screen list. An enum rather than twelve subclasses, because the jobs differ only in which screens they may open and store no extra column. |
| `security/AccessControl.java` | The single authorisation decision point: `canOpen(user, label)`, the screen catalogue with its area-of-work classification, the refusal message and the audit write. |
| `model/CleaningTask.java`, `service/CleaningTaskService.java` | The housekeeping worklist - the one operational team that had no record of its own. Backed by the new `data/cleaningtasks.txt`. |
| `gui/panels/StaffDashboardPanel.java` | One dashboard serving eleven jobs, with figures chosen from the account's profile, and a card listing that account's complete permissions. |
| `gui/panels/ReceptionPatientsPanel.java` | Patient register: search, register a walk-in, keep contact details current. Reuses `UserService`, `Validator` and the existing id generator. |
| `gui/panels/ReceptionAppointmentsPanel.java` | Appointment management **on behalf of** a patient. Reuses `AppointmentService` for slots, conflicts, rescheduling and status. |
| `gui/panels/ReceptionCheckInPanel.java` | The arrivals desk, driving the existing `Appointment.Status` journey the patient's own tracker reads. |
| `gui/panels/PharmacyQueuePanel.java` | Dispensing queue. Owns the fulfilment fields only; the prescriber's clinical fields are read-only. |
| `gui/panels/DiagnosticWorkbenchPanel.java` | One bench class serving laboratory and radiology as separate instances. Neither can load or act on the other's requests. |
| `gui/panels/AccountingOverviewPanel.java` | Read-only ledger, revenue summary and aged balances. Contains no control that writes to a bill. |
| `gui/panels/SecurityOperationsPanel.java` | Operational awareness without clinical detail, written specifically so security is **not** handed the clinical triage screen. |
| `gui/panels/AssetMaintenancePanel.java` | In service / out of service, and flagging a bed. No add, rename, delete or capacity change. |
| `gui/panels/HousekeepingPanel.java` | The turnaround worklist. Closing a bed job returns the bed to Available in the same operation. |
| `gui/panels/SupportDeskPanel.java` | The enquiries desk. Reads only; its single action sends a reminder about an existing booking. |
| `test/RbacTest.java` | 221 read-only authorisation and data-integrity checks, run by `VerifyDemoData`. |
| `test/RoleWorkflowTest.java`, `test/RunRoleWorkflows.java` | 78 end-to-end workflow checks. Refuses to run outside a scratch data folder. |
| `test/GuiRoleWalkthrough.java` | Signs in as every role, opens every permitted screen, captures a PNG of each, proves eight forbidden screens are refused. 155 checks. |
| `test/FigureCapture.java` | The few report figures that need a filter applied or a dialog open. |
| `test/AccessMatrix.java` | Prints the role-to-screen matrix from the compiled classes; the report's Figure 5 is rendered from its output. |

## Modified (10 existing files)

| File | Change |
|---|---|
| `model/AdminStaff.java` | Gains a `StaffProfile` field; `getMenuOptions()` and `getRoleDescription()` now answer from it. The old six-argument constructor is kept and infers the profile, so every existing call site still compiles. |
| `service/UserService.java` | Reads the optional ninth column as the profile, falling back to inference from the username. |
| `model/Doctor.java` | `Doctor Workload` and `Ward & Beds` removed from the doctor's menu. **Neither screen was changed or deleted** - only this role's route to it. |
| `model/Prescription.java`, `service/PrescriptionService.java` | Four optional fulfilment columns appended (status, dispenser, date, note). Rows written before the dispensary existed still load and read as pending. |
| `service/BedService.java` | New `markCleaned()`. Deliberately separate from `release()`, which is the discharge transition and sends a bed *to* cleaning. |
| `gui/PanelFactory.java` | Asks `AccessControl` before constructing anything; administrative screens dispatch on job profile. |
| `gui/MainFrame.java` | Shows the job profile rather than "Admin Staff" in the title, breadcrumb and sidebar. |
| `gui/panels/ManageUsersPanel.java` | Job profile selector in the add/edit dialog; the profile shown in the user list; dialog made taller so no field is clipped. |
| `gui/panels/DoctorWorkloadPanel.java`, `gui/panels/AuditTrailPanel.java` | Repeat the access check in their own constructors, so they refuse even if constructed directly. |
| `i18n/messages*.properties` | 376 new keys per language (969 total each). No existing key was changed or removed. |

## Doctor Workload is unchanged

`HIGH = 8`, `MEDIUM = 6`, and the banding expression are untouched. The bands are
asserted at their boundaries in `RbacTest`: 5 is LOW, 6 and 7 are MEDIUM, 8 is
HIGH.

## Data

`data/` is byte-for-byte unchanged apart from two things, both additive:

* `data/cleaningtasks.txt` is **new**, created on first use from the hospital as
  it actually stands (beds already awaiting cleaning, plus a routine job per
  consultation room and inpatient ward).
* `data/audit.txt` has rows **appended** - including the `ACCESS DENIED` entries
  written when the verification harness proved that refusals work.

No account, appointment, assessment, bill, prescription, lab request, ward,
department, insurance network, roster entry or feedback record was altered.
`users.txt` was not rewritten: the profile column is optional precisely so that
the shipped accounts did not have to be edited to gain a profile.

## Running the checks

```
# non-destructive - reads the real data folder
java -cp bin com.hms.test.VerifyDemoData              # 221 checks

# destructive suites - both refuse to run against data/
java -cp bin -Dhms.data.dir=/tmp/scratch com.hms.test.RunAllTests        # 418 checks
cp -r data /tmp/wf
java -cp bin -Dhms.data.dir=/tmp/wf com.hms.test.RunRoleWorkflows        # 78 checks

# graphical walkthrough; also writes the report's figures
java -cp bin com.hms.test.GuiRoleWalkthrough docs/figures-rbac
java -cp bin com.hms.test.GuiRoleWalkthrough docs/figures-rbac zh
java -cp bin com.hms.test.GuiRoleWalkthrough docs/figures-rbac ms        # 155 checks each

# the permission matrix behind Figure 5 of the report
java -cp bin com.hms.test.AccessMatrix > matrix.tsv
```

872 checks in total, all passing, on a clean `javac --release 8 -Xlint:all`
build with no warnings.
