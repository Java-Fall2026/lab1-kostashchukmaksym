package ua.clinic.util;

import ua.clinic.model.Appointment;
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

    public static String specialization(String value) {
        return ValidationHelper.requireAllowed(
                code(value, "Specialization"), ValidationHelper.SPECIALIZATIONS, "Specialization");
    }

    public static String status(String value) {
        return ValidationHelper.requireAllowed(code(value, "Status"), ValidationHelper.STATUSES, "Status");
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
        return Period.between(patient.getBirthDate(), LocalDate.now()).getYears();
    }
}
