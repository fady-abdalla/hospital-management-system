package com.hms.service;

import com.hms.model.Prescription;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Digital medication prescriptions issued onto a patient's record. */
public class PrescriptionService extends BaseService<Prescription> {

    @Override protected String fileName() { return "prescriptions.txt"; }
    @Override protected String idPrefix() { return "PR"; }
    @Override protected int minimumFields() { return 10; }

    @Override
    protected Prescription parse(String[] p) {
        return new Prescription(p[0], p[1], p[2], p[3], p[4], p[5], p[6],
                Integer.parseInt(p[7].trim()), p[8], p[9]);
    }

    public List<Prescription> getByPatient(String patientId) {
        List<Prescription> result = new ArrayList<>();
        for (Prescription p : getAll()) {
            if (p.getPatientId().equals(patientId)) result.add(p);
        }
        result.sort(Comparator.comparing(Prescription::getDate).reversed());
        return result;
    }

    public List<Prescription> getByDoctor(String doctorId) {
        List<Prescription> result = new ArrayList<>();
        for (Prescription p : getAll()) {
            if (p.getDoctorId().equals(doctorId)) result.add(p);
        }
        result.sort(Comparator.comparing(Prescription::getDate).reversed());
        return result;
    }

    public List<Prescription> getByAssessment(String assessmentId) {
        List<Prescription> result = new ArrayList<>();
        for (Prescription p : getAll()) {
            if (p.getAssessmentId().equals(assessmentId)) result.add(p);
        }
        return result;
    }

    public int countForUser(String userId) {
        int n = 0;
        for (Prescription p : getAll()) {
            if (p.getPatientId().equals(userId) || p.getDoctorId().equals(userId)) n++;
        }
        return n;
    }
}
