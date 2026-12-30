package ua.clinic.model;

import ua.clinic.util.ClinicUtils;
import ua.common.BaseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class Appointment extends BaseEntity {

    private final Patient patient;
    private final Doctor doctor;
    private final LocalDate appointmentDate;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private AppointmentStatus status;

    public Appointment(Patient patient, Doctor doctor, LocalDate appointmentDate, LocalTime startTime, LocalTime endTime, AppointmentStatus status) {
        super();
        this.patient = ClinicUtils.requireNotNull(patient, "Patient");
        this.doctor = ClinicUtils.requireNotNull(doctor, "Doctor");
        this.appointmentDate = ClinicUtils.requireNotNull(appointmentDate, "Appointment date");
        this.startTime = ClinicUtils.requireNotNull(startTime, "Start time");
        this.endTime = ClinicUtils.endTime(endTime, this.startTime);
        setStatus(status);
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public final void setStatus(AppointmentStatus status) {
        this.status = ClinicUtils.requireNotNull(status, "Status");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Appointment other = (Appointment) o;
        return Objects.equals(doctor, other.doctor) && Objects.equals(appointmentDate, other.appointmentDate) && Objects.equals(startTime, other.startTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(doctor, appointmentDate, startTime);
    }

    @Override
    public String toString() {
        return "Appointment{"
                + "patient=" + patient
                + ", doctor=" + doctor
                + ", appointmentDate=" + appointmentDate
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", status=" + status
                + ", createdAt=" + createdAt + "}";
    }
}
