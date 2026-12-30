package ua.clinic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.clinic.io.ClinicParsers;
import ua.clinic.io.CsvLoader;
import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Doctor;
import ua.clinic.model.Patient;
import ua.clinic.util.ClinicUtils;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.out.println("=== 1. Читання файлів ===");
        List<Patient> patients = CsvLoader.load(Path.of("data", "patients.csv"), ClinicParsers::parsePatient);
        List<Doctor> doctors = CsvLoader.load(Path.of("data", "doctors.csv"), ClinicParsers::parseDoctor);
        System.out.println("Пацієнтів: " + patients.size() + ", лікарів: " + doctors.size());

        System.out.println("\n=== 2. Відсутній файл ===");
        List<Patient> missing = CsvLoader.load(Path.of("data", "missing.csv"), ClinicParsers::parsePatient);
        System.out.println("Програма працює далі, записів: " + missing.size());

        System.out.println("\n=== 3. Некоректне значення в сеттері ===");
        if (patients.isEmpty() || doctors.isEmpty()) {
            log.error("No data to create an appointment");
            return;
        }
        Appointment appointment = new Appointment(patients.get(0), doctors.get(0), LocalDate.of(2027, 1, 15),
                LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentStatus.SCHEDULED);
        log.info("Created {}", appointment);
        try {
            appointment.setStatus(null);
        } catch (IllegalArgumentException e) {
            log.warn("Status was not changed: {}", e.getMessage());
            System.out.println("Статус залишився: " + appointment.getStatus());
        }
        System.out.println("Тривалість прийому, хв: " + ClinicUtils.durationMinutes(appointment));
        log.info("Demonstration finished");
    }
}
