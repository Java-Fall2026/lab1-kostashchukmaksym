package ua.clinic;

import ua.clinic.model.Appointment;
import ua.clinic.model.Doctor;
import ua.clinic.model.MedicalRecord;
import ua.clinic.model.Patient;
import ua.clinic.util.ClinicUtils;

import java.time.LocalDate;
import java.time.LocalTime;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== 1. Конструктор і фабричний метод ===");
        Patient patient = Patient.of(" mc-1001 ", "Олена Коваль", LocalDate.of(1995, 3, 14));
        Doctor doctor = Doctor.of(" lic-204 ", "Іван Мельник", " cardiology ");
        LocalDate date = LocalDate.of(2027, 1, 15);
        Appointment appointment = new Appointment(
                patient, doctor, date, LocalTime.of(10, 0), LocalTime.of(10, 30), "scheduled");
        MedicalRecord record = new MedicalRecord("rec-9001", appointment, "гіпертензія", 850);
        System.out.println(patient);
        System.out.println(appointment);

        System.out.println("\n=== 2. Нормалізація ===");
        System.out.println("\" lic-204 \" -> \"" + doctor.getLicenseNumber() + "\"");
        System.out.println("\" cardiology \" -> \"" + doctor.getSpecialization() + "\"");

        System.out.println("\n=== 3. Порушення правил ===");
        try {
            Patient.of("   ", "Петро Бондар", LocalDate.of(2000, 1, 1));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            Doctor.of("LIC-300", "Анна Шевчук", "surgery");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            new Appointment(patient, doctor, date, LocalTime.of(12, 0), LocalTime.of(11, 0), "scheduled");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n=== 4. Некоректне значення через сеттер ===");
        try {
            appointment.setStatus("done");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Статус не змінився: " + appointment.getStatus());
        appointment.setStatus("completed");
        System.out.println("Новий статус: " + appointment.getStatus());

        System.out.println("\n=== 5. Порівняння об'єктів ===");
        Patient samePatient = Patient.of("MC-1001", "Олена Коваль", LocalDate.of(1995, 3, 14));
        Patient otherPatient = Patient.of("MC-1002", "Олена Коваль", LocalDate.of(1995, 3, 14));
        System.out.println("==: " + (patient == samePatient));
        System.out.println("equals: " + patient.equals(samePatient));
        System.out.println("hashCode: " + patient.hashCode() + " / " + samePatient.hashCode());
        System.out.println("equals для різних: " + patient.equals(otherPatient));

        System.out.println("\n=== 6. Обчислювані методи ===");
        System.out.println("Тривалість прийому, хв: " + ClinicUtils.durationMinutes(appointment));
        System.out.println("Вік пацієнта, повних років: " + ClinicUtils.patientAge(patient));

        System.out.println("\n=== 7. Усі сутності ===");
        System.out.println(patient);
        System.out.println(doctor);
        System.out.println(appointment);
        System.out.println(record);

    }
}
