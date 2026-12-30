package ua.clinic;

import ua.clinic.io.ClinicParsers;
import ua.clinic.io.CsvLoader;
import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Doctor;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;
import ua.clinic.repository.DuplicateIdentityException;
import ua.clinic.repository.GenericRepository;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

public class Main {

    public static void main(String[] args) {
        GenericRepository<Patient> patients = new GenericRepository<>(Patient.class, Patient::nationalId);
        GenericRepository<Doctor> doctors = new GenericRepository<>(Doctor.class, Doctor::licenseNumber);
        GenericRepository<Appointment> appointments = new GenericRepository<>(Appointment.class,
                a -> a.getDoctor().licenseNumber() + "|" + a.getAppointmentDate() + "|" + a.getStartTime());

        System.out.println("=== 1. Наповнення з CSV ===");
        CsvLoader.load(Path.of("data", "patients.csv"), ClinicParsers::parsePatient)
                .forEach(patients::addIfAbsent);
        System.out.println("Пацієнтів у репозиторії: " + patients.size());

        System.out.println("\n=== 2. Три репозиторії та пошук ===");
        Patient patient = new Patient("MC-2000", "Анна Шевчук", LocalDate.of(2001, 5, 20));
        Doctor doctor = new Doctor("LIC-204", "Іван Мельник", Specialization.CARDIOLOGY);
        Appointment appointment = new Appointment(patient, doctor, LocalDate.of(2027, 1, 15),
                LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentStatus.SCHEDULED);
        patients.add(patient);
        doctors.add(doctor);
        appointments.add(appointment);
        System.out.println("Пацієнт MC-2000 знайдений: " + patients.findByIdentity("MC-2000").isPresent());
        System.out.println("Лікар LIC-204 знайдений: " + doctors.findByIdentity("LIC-204").isPresent());
        System.out.println("Прийом знайдений: "
                + appointments.findByIdentity("LIC-204|2027-01-15|10:00").isPresent());
        System.out.println("Пацієнт MC-9999 знайдений: " + patients.findByIdentity("MC-9999").isPresent());

        System.out.println("\n=== 3. Дублікати ===");
        try {
            patients.add(patient);
        } catch (DuplicateIdentityException e) {
            System.out.println("add кинув виняток: " + e.getMessage());
        }
        System.out.println("addIfAbsent повернув: " + patients.addIfAbsent(patient));

        System.out.println("\n=== 4. Видалення ===");
        System.out.println("Наявний: " + patients.removeByIdentity("MC-2000"));
        System.out.println("Відсутній: " + patients.removeByIdentity("MC-2000"));
    }
}
