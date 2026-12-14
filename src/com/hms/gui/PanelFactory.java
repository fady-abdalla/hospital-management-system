package com.hms.gui;

import com.hms.gui.panels.AssignedPatientsPanel;
import com.hms.gui.panels.AuditTrailPanel;
import com.hms.gui.panels.CaregiverPanel;
import com.hms.gui.panels.ChatbotPanel;
import com.hms.gui.panels.CheckInPanel;
import com.hms.gui.panels.DischargeSummaryPanel;
import com.hms.gui.panels.DoctorWorkloadPanel;
import com.hms.gui.panels.EmergencyTriagePanel;
import com.hms.gui.panels.HospitalOverviewPanel;
import com.hms.gui.panels.NotificationCentrePanel;
import com.hms.gui.panels.PatientJourneyPanel;
import com.hms.gui.panels.RecordVitalsPanel;
import com.hms.gui.panels.WaitingListPanel;
import com.hms.gui.panels.WardBedPanel;
import com.hms.gui.panels.AdminBillingPanel;
import com.hms.gui.panels.AdminDashboardPanel;
import com.hms.gui.panels.AdminLabRequestsPanel;
import com.hms.gui.panels.BookAppointmentPanel;
import com.hms.gui.panels.ConfigureRatesPanel;
import com.hms.gui.panels.DoctorAppointmentsPanel;
import com.hms.gui.panels.DoctorAssignmentsPanel;
import com.hms.gui.panels.DoctorDashboardPanel;
import com.hms.gui.panels.DoctorLabRequestPanel;
import com.hms.gui.panels.DoctorPrescriptionsPanel;
import com.hms.gui.panels.DoctorRosterPanel;
import com.hms.gui.panels.DoctorRosterViewPanel;
import com.hms.gui.panels.GiveFeedbackPanel;
import com.hms.gui.panels.LogAssessmentPanel;
import com.hms.gui.panels.ManageDepartmentsPanel;
import com.hms.gui.panels.ManageUsersPanel;
import com.hms.gui.panels.ManageWardsPanel;
import com.hms.gui.panels.ManagerDashboardPanel;
import com.hms.gui.panels.MedicalHistoryPanel;
import com.hms.gui.panels.PatientBillingPanel;
import com.hms.gui.panels.PatientDashboardPanel;
import com.hms.gui.panels.ProfilePanel;
import com.hms.gui.panels.ReportsPanel;
import com.hms.gui.theme.UIComponents;
import com.hms.model.AdminStaff;
import com.hms.model.Doctor;
import com.hms.model.MedicalManager;
import com.hms.model.Nurse;
import com.hms.model.Patient;
import com.hms.model.User;

import javax.swing.JComponent;

/**
 * Turns a menu label from {@link User#getMenuOptions()} into the screen that
 * serves it.
 * <p>
 * This is the mechanism that makes role-based access control <b>structural</b>
 * rather than a matter of discipline: {@code MainFrame} can only ever build the
 * labels the logged-in {@code User} object itself returned, and this factory
 * additionally re-checks the runtime type before constructing a role-specific
 * panel. A patient therefore has no code path at all that reaches
 * {@code ManageUsersPanel}, even if a label were mistyped.
 * <p>
 * OOP CONCEPT - POLYMORPHISM: the {@code user} parameter is declared as the
 * abstract supertype {@code User}, and the correct family of screens is chosen
 * from its runtime class.
 */
public final class PanelFactory {

    private PanelFactory() { /* static factory - never instantiated */ }

    /**
     * A small glyph shown beside each navigation label. Only characters from the
     * widely-supported Geometric Shapes and Dingbats blocks are used, so the
     * sidebar renders correctly with the default Windows and Linux sans-serif
     * fonts rather than showing missing-glyph boxes.
     */
    public static String iconFor(String label) {
        switch (label) {
            case "Dashboard":                return "\u25A0"; // filled square
            case "My Profile":               return "\u25CF"; // filled circle
            case "Manage Users":             return "\u25C6"; // filled diamond
            case "Doctor Assignments":       return "\u25B6"; // right triangle
            case "Hospital Assets":          return "\u271A"; // heavy cross
            case "Rates & Insurance":        return "\u25B2"; // up triangle
            case "Lab / Imaging Requests":   return "\u25D0"; // half circle
            case "Lab / Imaging":            return "\u25D0";
            case "Billing":                  return "\u25A4"; // squared fill
            case "Departments":              return "\u25A6";
            case "Doctor Roster":            return "\u25A5";
            case "My Roster":                return "\u25A5";
            case "Analytical Reports":       return "\u25A7";
            case "My Appointments":          return "\u25A3";
            case "Log Assessment":           return "\u270E"; // pencil
            case "Prescriptions & Feedback": return "\u2714"; // check mark
            case "Book Appointment":         return "\u25A3";
            case "Medical History":          return "\u25A8";
            case "Give Feedback":            return "\u2605"; // star
            case "Hospital Overview":        return "\u25A0";
            case "Emergency Cases":          return "\u26A0"; // warning sign
            case "Ward & Beds":              return "\u25A6";
            case "Notifications":            return "\u2709"; // envelope
            case "Hospital Assistant":       return "\u263A"; // smiling face
            case "Audit Trail":              return "\u25A7";
            case "Doctor Workload":          return "\u25A5";
            case "Record Vital Signs":       return "\u2665"; // heart
            case "Assigned Patients":        return "\u25CF";
            case "Check In":                 return "\u25A3";
            case "My Journey":               return "\u25B6";
            case "Waiting List":             return "\u25D0";
            case "My Caregivers":            return "\u25CB";
            case "Discharge Summary":        return "\u25A8";
            default:                         return "\u25AA";
        }
    }

    /**
     * Builds the screen for one navigation label.
     *
     * @param label the menu entry, guaranteed to have come from {@code user.getMenuOptions()}
     * @param user  the signed-in account
     * @return the screen, or a friendly placeholder if the pairing is not valid
     */
    public static JComponent create(String label, User user) {
        if (user instanceof AdminStaff) {
            AdminStaff admin = (AdminStaff) user;
            switch (label) {
                case "Dashboard":              return new AdminDashboardPanel();
                case "My Profile":             return new ProfilePanel(admin);
                case "Manage Users":           return new ManageUsersPanel();
                case "Doctor Assignments":     return new DoctorAssignmentsPanel();
                case "Hospital Assets":        return new ManageWardsPanel();
                case "Rates & Insurance":      return new ConfigureRatesPanel();
                case "Lab / Imaging Requests": return new AdminLabRequestsPanel();
                case "Billing":                return new AdminBillingPanel();
                case "Audit Trail":            return new AuditTrailPanel(user);
                case "Doctor Workload":        return new DoctorWorkloadPanel(user);
                case "Hospital Overview":      return new HospitalOverviewPanel(user);
                case "Emergency Cases":        return new EmergencyTriagePanel(user);
                case "Ward & Beds":            return new WardBedPanel(user);
                case "Notifications":          return new NotificationCentrePanel(user);
                case "Hospital Assistant":     return new ChatbotPanel(user);
                default:                       return notAvailable(label);
            }
        }
        if (user instanceof MedicalManager) {
            MedicalManager manager = (MedicalManager) user;
            switch (label) {
                case "Dashboard":          return new ManagerDashboardPanel(manager);
                case "My Profile":         return new ProfilePanel(manager);
                case "Departments":        return new ManageDepartmentsPanel(manager);
                case "Doctor Roster":      return new DoctorRosterPanel(manager);
                case "Analytical Reports": return new ReportsPanel();
                case "Doctor Workload":    return new DoctorWorkloadPanel(user);
                case "Audit Trail":        return new AuditTrailPanel(user);
                case "Hospital Overview":      return new HospitalOverviewPanel(user);
                case "Emergency Cases":        return new EmergencyTriagePanel(user);
                case "Ward & Beds":            return new WardBedPanel(user);
                case "Notifications":          return new NotificationCentrePanel(user);
                case "Hospital Assistant":     return new ChatbotPanel(user);
                default:                   return notAvailable(label);
            }
        }
        if (user instanceof Doctor) {
            Doctor doctor = (Doctor) user;
            switch (label) {
                case "Dashboard":                return new DoctorDashboardPanel(doctor);
                case "My Profile":               return new ProfilePanel(doctor);
                case "My Appointments":          return new DoctorAppointmentsPanel(doctor);
                case "Log Assessment":           return new LogAssessmentPanel(doctor);
                case "Prescriptions & Feedback": return new DoctorPrescriptionsPanel(doctor);
                case "Lab / Imaging":            return new DoctorLabRequestPanel(doctor);
                case "My Roster":                return new DoctorRosterViewPanel(doctor);
                case "Record Vital Signs":       return new RecordVitalsPanel(user);
                case "Doctor Workload":          return new DoctorWorkloadPanel(user);
                case "Hospital Overview":      return new HospitalOverviewPanel(user);
                case "Emergency Cases":        return new EmergencyTriagePanel(user);
                case "Ward & Beds":            return new WardBedPanel(user);
                case "Notifications":          return new NotificationCentrePanel(user);
                case "Hospital Assistant":     return new ChatbotPanel(user);
                default:                         return notAvailable(label);
            }
        }
        if (user instanceof Nurse) {
            Nurse nurse = (Nurse) user;
            switch (label) {
                case "Dashboard":              return new HospitalOverviewPanel(user);
                case "My Profile":             return new ProfilePanel(nurse);
                case "Assigned Patients":      return new AssignedPatientsPanel(nurse);
                case "Record Vital Signs":     return new RecordVitalsPanel(user);
                case "Hospital Overview":      return new HospitalOverviewPanel(user);
                case "Emergency Cases":        return new EmergencyTriagePanel(user);
                case "Ward & Beds":            return new WardBedPanel(user);
                case "Notifications":          return new NotificationCentrePanel(user);
                case "Hospital Assistant":     return new ChatbotPanel(user);
                default:                       return notAvailable(label);
            }
        }
        if (user instanceof Patient) {
            Patient patient = (Patient) user;
            switch (label) {
                case "Dashboard":        return new PatientDashboardPanel(patient);
                case "My Profile":       return new ProfilePanel(patient);
                case "Book Appointment": return new BookAppointmentPanel(patient);
                case "Medical History":  return new MedicalHistoryPanel(patient);
                case "Billing":          return new PatientBillingPanel(patient);
                case "Give Feedback":    return new GiveFeedbackPanel(patient);
                case "Check In":         return new CheckInPanel(patient);
                case "My Journey":       return new PatientJourneyPanel(patient);
                case "Waiting List":     return new WaitingListPanel(user);
                case "My Caregivers":    return new CaregiverPanel(patient);
                case "Discharge Summary": return new DischargeSummaryPanel(patient);
                case "Notifications":    return new NotificationCentrePanel(user);
                case "Hospital Assistant": return new ChatbotPanel(user);
                default:                 return notAvailable(label);
            }
        }
        return notAvailable(label);
    }

    private static JComponent notAvailable(String label) {
        return UIComponents.emptyState("\"" + label + "\" is not available for your role",
                "Your account does not have permission to open this screen. "
                        + "Please choose another item from the menu on the left.");
    }
}
