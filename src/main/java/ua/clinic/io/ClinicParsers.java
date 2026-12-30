package ua.clinic.io;

import ua.clinic.exception.InvalidDataException;
import ua.clinic.model.Doctor;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class ClinicParsers {

    private static final int COLUMNS = 3;

    private ClinicParsers() {
    }

    public static Patient parsePatient(String line, int lineNumber) throws InvalidDataException {
        String[] parts = split(line, lineNumber);
        try {
            return Patient.of(parts[0], parts[1], LocalDate.parse(parts[2].trim()));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw invalid(lineNumber, e);
        }
    }

    public static Doctor parseDoctor(String line, int lineNumber) throws InvalidDataException {
        String[] parts = split(line, lineNumber);
        try {
            Specialization specialization = Specialization.valueOf(parts[2].trim().toUpperCase(Locale.ROOT));
            return Doctor.of(parts[0], parts[1], specialization);
        } catch (IllegalArgumentException e) {
            throw invalid(lineNumber, e);
        }
    }

    private static String[] split(String line, int lineNumber) throws InvalidDataException {
        String[] parts = line.split(",", -1);
        if (parts.length != COLUMNS) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": expected " + COLUMNS + " columns, got: " + parts.length);
        }
        return parts;
    }

    private static InvalidDataException invalid(int lineNumber, Exception cause) {
        return new InvalidDataException("Line " + lineNumber + ": " + cause.getMessage(), cause);
    }
}
