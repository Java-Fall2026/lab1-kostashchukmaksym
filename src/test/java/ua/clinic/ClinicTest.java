package ua.clinic;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.clinic.exception.InvalidDataException;
import ua.clinic.io.ClinicParsers;
import ua.clinic.io.CsvLoader;
import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Doctor;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;
import ua.clinic.util.ClinicUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClinicTest {

    @Test
    @DisplayName("Valid patient row creates a normalized patient")
    void parsesPatient() throws InvalidDataException {
        Patient patient = ClinicParsers.parsePatient(" mc-1 ,Ann Lee,2000-01-01", 2);
        assertEquals(new Patient("MC-1", "Ann Lee", LocalDate.of(2000, 1, 1)), patient);
    }

    @Test
    @DisplayName("Valid doctor row creates a doctor")
    void parsesDoctor() throws InvalidDataException {
        Doctor doctor = ClinicParsers.parseDoctor("lic-1,Bob Ray,neurology", 2);
        assertEquals(Specialization.NEUROLOGY, doctor.specialization());
    }

    @Test
    @DisplayName("Bad date is reported with line number and cause")
    void rejectsBadDate() {
        InvalidDataException e = assertThrows(InvalidDataException.class,
                () -> ClinicParsers.parsePatient("MC-1,Ann Lee,01.01.2000", 7));
        assertTrue(e.getMessage().startsWith("Line 7:"));
        assertInstanceOf(DateTimeParseException.class, e.getCause());
    }

    @Test
    @DisplayName("Wrong column count is rejected")
    void rejectsMissingColumn() {
        assertThrows(InvalidDataException.class, () -> ClinicParsers.parsePatient("MC-1,Ann Lee", 3));
    }

    @Test
    @DisplayName("Unknown specialization is rejected")
    void rejectsUnknownSpecialization() {
        assertThrows(InvalidDataException.class, () -> ClinicParsers.parseDoctor("LIC-1,Bob Ray,SURGERY", 4));
    }

    @Test
    @DisplayName("Loader skips a bad row and keeps reading")
    void skipsBadRow(@TempDir Path dir) throws IOException {
        Path file = Files.write(dir.resolve("patients.csv"), List.of(
                "nationalId,fullName,birthDate",
                "MC-1,Ann Lee,2000-01-01",
                ",No Id,2000-01-01",
                "MC-2,Tom Fox,1990-05-05"));
        assertEquals(2, CsvLoader.load(file, ClinicParsers::parsePatient).size());
    }

    @Test
    @DisplayName("Missing file gives an empty list")
    void handlesMissingFile(@TempDir Path dir) {
        assertTrue(CsvLoader.load(dir.resolve("none.csv"), ClinicParsers::parsePatient).isEmpty());
    }

    @Test
    @DisplayName("Duration and age are calculated")
    void calculatesValues() {
        Patient patient = new Patient("MC-1", "Ann Lee", LocalDate.now().minusYears(10));
        Doctor doctor = new Doctor("LIC-1", "Bob Ray", Specialization.DENTISTRY);
        Appointment appointment = new Appointment(patient, doctor, LocalDate.of(2027, 1, 15),
                LocalTime.of(10, 0), LocalTime.of(10, 45), AppointmentStatus.SCHEDULED);
        assertEquals(45, ClinicUtils.durationMinutes(appointment));
        assertEquals(10, ClinicUtils.patientAge(patient));
    }
}
