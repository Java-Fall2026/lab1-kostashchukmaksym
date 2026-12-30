package ua.clinic.model;

import ua.clinic.util.ClinicUtils;
import ua.common.BaseEntity;

import java.util.Objects;

public class MedicalRecord extends BaseEntity {

    private final String recordId;
    private final Appointment appointment;
    private final String diagnosis;
    private final double treatmentCost;

    public MedicalRecord(String recordId, Appointment appointment, String diagnosis, double treatmentCost) {
        super();
        this.recordId = ClinicUtils.code(recordId, "Record ID");
        this.appointment = ClinicUtils.requireNotNull(appointment, "Appointment");
        this.diagnosis = ClinicUtils.text(diagnosis, "Diagnosis");
        this.treatmentCost = ClinicUtils.cost(treatmentCost);
    }

    public String getRecordId() {
        return recordId;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public double getTreatmentCost() {
        return treatmentCost;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MedicalRecord other = (MedicalRecord) o;
        return Objects.equals(recordId, other.recordId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordId);
    }

    @Override
    public String toString() {
        return "MedicalRecord{"
                + "recordId=" + recordId
                + ", appointment=" + appointment
                + ", diagnosis=" + diagnosis
                + ", treatmentCost=" + ClinicUtils.formatMoney(treatmentCost)
                + ", createdAt=" + createdAt + "}";
    }
}
