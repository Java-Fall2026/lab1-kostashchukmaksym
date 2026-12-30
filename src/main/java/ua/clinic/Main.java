package ua.clinic;

import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Doctor;
import ua.clinic.model.MedicalRecord;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;
import ua.clinic.util.ClinicUtils;

import java.time.LocalDate;
import java.time.LocalTime;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== 1. Record та його компоненти ===");
        Patient patient = Patient.of(" mc-1001 ", "Олена Коваль", LocalDate.of(2015, 3, 14));
        Doctor doctor = Doctor.of("lic-204", "Іван Мельник", Specialization.CARDIOLOGY);
        System.out.println(patient.nationalId() + ", " + patient.fullName() + ", " + patient.birthDate());

        System.out.println("\n=== 2. Enum ===");
        for (Specialization specialization : Specialization.values()) {
            System.out.println(specialization + ": " + specialization.getConsultationPrice() + " грн");
        }
        try {
            Specialization.valueOf("SURGERY");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n=== 3. Switch-вирази ===");
        Appointment appointment = new Appointment(patient, doctor, LocalDate.of(2027, 1, 15),
                LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentStatus.SCHEDULED);
        appointment.setStatus(ClinicUtils.nextStatus(appointment.getStatus()));
        System.out.println("Наступний статус: " + appointment.getStatus());
        System.out.println("Знижка пацієнта: " + ClinicUtils.discountRate(patient));

        System.out.println("\n=== 4. Невалідні дані ===");
        try {
            new Patient("   ", "Петро Бондар", LocalDate.of(2000, 1, 1));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n=== 5. equals та hashCode ===");
        Patient samePatient = Patient.of("MC-1001", "Олена Коваль", LocalDate.of(2015, 3, 14));
        System.out.println("equals: " + patient.equals(samePatient));
        System.out.println("hashCode: " + patient.hashCode() + " / " + samePatient.hashCode());

        System.out.println("\n=== 6. Згенерований toString ===");
        MedicalRecord record = new MedicalRecord("rec-9001", appointment, "аритмія", 850);
        System.out.println(patient);
        System.out.println(doctor);
        System.out.println(record);

        System.out.println("\n=== Обчислювані методи ===");
        System.out.println("Тривалість прийому, хв: " + ClinicUtils.durationMinutes(appointment));
        System.out.println("Вік пацієнта, повних років: " + ClinicUtils.patientAge(patient));
    }
}
