package ua.clinic.model;

import ua.clinic.util.ClinicUtils;

import java.util.Comparator;

public record MedicalRecord(String recordId, Appointment appointment, String diagnosis, double treatmentCost)
        implements Comparable<MedicalRecord> {

    private static final Comparator<MedicalRecord> NATURAL_ORDER = Comparator
            .comparingDouble(MedicalRecord::treatmentCost)
            .thenComparing(MedicalRecord::recordId)
            .thenComparing(MedicalRecord::diagnosis)
            .thenComparing(r -> r.appointment().getDoctor().licenseNumber())
            .thenComparing(r -> r.appointment().getDoctor().name())
            .thenComparing(r -> r.appointment().getDoctor().specialization())
            .thenComparing(r -> r.appointment().getAppointmentDate())
            .thenComparing(r -> r.appointment().getStartTime());

    public MedicalRecord {
        recordId = ClinicUtils.code(recordId, "Record ID");
        ClinicUtils.requireNotNull(appointment, "Appointment");
        diagnosis = ClinicUtils.text(diagnosis, "Diagnosis");
        treatmentCost = ClinicUtils.cost(treatmentCost);
    }

    @Override
    public int compareTo(MedicalRecord other) {
        return NATURAL_ORDER.compare(this, other);
    }
}
