package ua.clinic.model;

import ua.clinic.util.ClinicUtils;

public record MedicalRecord(String recordId, Appointment appointment, String diagnosis, double treatmentCost) {

    public MedicalRecord {
        recordId = ClinicUtils.code(recordId, "Record ID");
        ClinicUtils.requireNotNull(appointment, "Appointment");
        diagnosis = ClinicUtils.text(diagnosis, "Diagnosis");
        treatmentCost = ClinicUtils.cost(treatmentCost);
    }
}
