package com.hms.model;

/** A digital medication prescription written onto a patient's record. */
public class Prescription implements Identifiable {

    private final String prescriptionId;
    private final String assessmentId;
    private final String patientId;
    private final String doctorId;
    private String medication;
    private String dosage;
    private String frequency;
    private int durationDays;
    private String instructions;
    private final String date;

    public Prescription(String prescriptionId, String assessmentId, String patientId, String doctorId,
                        String medication, String dosage, String frequency, int durationDays,
                        String instructions, String date) {
        this.prescriptionId = prescriptionId;
        this.assessmentId = assessmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medication = medication == null ? "" : medication;
        this.dosage = dosage == null ? "" : dosage;
        this.frequency = frequency == null ? "" : frequency;
        this.durationDays = Math.max(1, durationDays);
        this.instructions = instructions == null ? "" : instructions;
        this.date = date;
    }

    @Override
    public String getId() { return prescriptionId; }

    public String getPrescriptionId() { return prescriptionId; }
    public String getAssessmentId() { return assessmentId; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public String getDate() { return date; }

    public String getMedication() { return medication; }
    public void setMedication(String medication) { this.medication = medication; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = Math.max(1, durationDays); }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    /** @return a pharmacy-style one-liner, e.g. "Amoxicillin 500mg - 3x daily for 7 day(s)". */
    public String getSummary() {
        return medication + " " + dosage + " - " + frequency + " for " + durationDays + " day(s)";
    }

    @Override
    public String toFileString() {
        return String.join("|", prescriptionId, assessmentId, patientId, doctorId,
                c(medication), c(dosage), c(frequency), String.valueOf(durationDays),
                c(instructions), date);
    }

    private static String c(String s) {
        return s == null ? "" : s.replace("|", ";").replace("\n", " ").replace("\r", " ");
    }

    @Override
    public String toString() { return prescriptionId + " - " + medication; }
}
