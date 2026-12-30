package ua.clinic.util;

import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Patient;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;

public class ClinicUtils {

    private ClinicUtils() {
    }

    public static <T> T requireNotNull(T value, String fieldName) {
        return ValidationHelper.requireNotNull(value, fieldName);
    }

    public static String code(String value, String fieldName) {
        return FormatHelper.normalize(ValidationHelper.requireNotBlank(value, fieldName));
    }

    public static String text(String value, String fieldName) {
        return FormatHelper.capitalize(ValidationHelper.requireNotBlank(value, fieldName));
    }

    public static LocalDate birthDate(LocalDate value) {
        return ValidationHelper.requireNotFuture(value, "Birth date");
    }

    public static LocalTime endTime(LocalTime value, LocalTime startTime) {
        return ValidationHelper.requireAfter(value, startTime, "End time");
    }

    public static double cost(double value) {
        return ValidationHelper.requireNotNegative(value, "Treatment cost");
    }

    public static String formatMoney(double value) {
        return FormatHelper.formatMoney(value);
    }

    public static long durationMinutes(Appointment appointment) {
        requireNotNull(appointment, "Appointment");
        return Duration.between(appointment.getStartTime(), appointment.getEndTime()).toMinutes();
    }

    public static int patientAge(Patient patient) {
        requireNotNull(patient, "Patient");
        return Period.between(patient.birthDate(), LocalDate.now()).getYears();
    }

    public static AppointmentStatus nextStatus(AppointmentStatus status) {
        requireNotNull(status, "Status");
        return switch (status) {
            case SCHEDULED -> AppointmentStatus.IN_PROGRESS;
            case IN_PROGRESS, COMPLETED -> AppointmentStatus.COMPLETED;
            case CANCELLED -> AppointmentStatus.CANCELLED;
        };
    }

    public static double discountRate(Patient patient) {
        Integer age = patientAge(patient);
        return switch (age) {
            case Integer years when years < 18 -> 0.2;
            case Integer years when years >= 60 -> 0.15;
            default -> 0.0;
        };
    }
}
