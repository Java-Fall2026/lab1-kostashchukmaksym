package ua.clinic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.clinic.io.ClinicParsers;
import ua.clinic.io.CsvLoader;
import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Doctor;
import ua.clinic.model.MedicalRecord;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;
import ua.clinic.repository.MedicalRecordRepository;
import ua.clinic.repository.PatientRepository;
import ua.clinic.repository.SortOrder;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        PatientRepository patients = new PatientRepository();
        MedicalRecordRepository records = new MedicalRecordRepository();

        title("1. Наповнення репозиторіїв");
        CsvLoader.load(Path.of("data", "patients.csv"), ClinicParsers::parsePatient)
                .forEach(patients::addIfAbsent);
        Doctor cardiologist = new Doctor("LIC-204", "Іван Мельник", Specialization.CARDIOLOGY);
        Doctor pediatrician = new Doctor("LIC-206", "Тарас Поліщук", Specialization.PEDIATRICS);
        Patient first = patients.findAll().get(0);
        records.add(record("REC-1", first, cardiologist, 10, "Аритмія", 850.50));
        records.add(record("REC-2", first, cardiologist, 11, "Гіпертензія", 850.00));
        records.add(record("REC-3", first, pediatrician, 12, "Бронхіт", 500));

        title("2. Сортування");
        print("Природний порядок", patients.findAllSorted(Comparator.naturalOrder()).stream());
        print("За датою народження", patients.sortByBirthDate().stream());
        print("Рік за спаданням, потім ім'я", patients.sortByYearDescThenName().stream());
        print("Вартість за спаданням", records.sortByCostDesc().stream());
        print("Діагноз, потім вартість", records.sortByDiagnosisThenCostDesc().stream());

        title("3. Сортування за identity");
        print("ASC", patients.findAllSortedByIdentity(SortOrder.ASC).stream());
        print("DESC", patients.findAllSortedByIdentity(SortOrder.DESC).stream());

        title("4. TreeSet з компаратором");
        Set<Patient> byName = new TreeSet<>(Comparator.comparing(Patient::fullName));
        byName.add(new Patient("A-1", "Анна Шевчук", LocalDate.of(2000, 1, 1)));
        byName.add(new Patient("A-2", "Анна Шевчук", LocalDate.of(1990, 1, 1)));
        System.out.println("Додано 2 різних пацієнтів, у TreeSet елементів: " + byName.size());

        title("5. Пошук");
        LocalDate from = LocalDate.of(1990, 1, 1);
        LocalDate to = LocalDate.of(2000, 12, 31);
        print("Ім'я містить 'коваль'", patients.findByName("коваль").stream());
        print("Народжені 1990-2000", patients.findByBirthDateRange(from, to).stream());
        print("Ім'я та діапазон", patients.findByNameAndBirthDateRange("олена", from, to).stream());
        print("Роки народження", patients.findBirthYears().stream());
        print("Двоє наймолодших", patients.findYoungest(2).stream());
        print("Діагноз містить 'ит'", records.findByDiagnosis("ит").stream());
        print("Вартість 800-900", records.findByCostRange(800, 900).stream());
        print("Діагноз і вартість", records.findByDiagnosisAndMinCost("арит", 800).stream());

        title("6. Optional");
        patients.findFirstByName("олена").ifPresent(p -> System.out.println("Знайдено: " + p.fullName()));
        System.out.println(records.findFirstByDiagnosis("перелом")
                .map(MedicalRecord::recordId)
                .orElse("Запис не знайдено"));

        title("7. Групування та агрегація");
        System.out.println("За спеціалізацією: " + records.groupBySpecialization());
        System.out.println("Середня вартість: " + records.averageCostBySpecialization());
        System.out.println("Пацієнти за роками: " + patients.groupByBirthYear());
        System.out.println("Статистика: " + records.costStatistics());
        System.out.println("Загальна вартість: " + records.totalCost());

        title("8. Повторне використання стріму");
        Stream<Patient> stream = patients.stream();
        System.out.println("Перший прохід: " + stream.count());
        try {
            stream.count();
        } catch (IllegalStateException e) {
            log.error("Stream was reused", e);
            System.out.println("Стрім уже використано, програма працює далі");
        }
    }

    private static void title(String text) {
        System.out.println("\n=== " + text + " ===");
    }

    private static void print(String label, Stream<?> items) {
        System.out.println(label + ":");
        items.forEach(item -> System.out.println("  " + item));
    }

    private static MedicalRecord record(
            String id, Patient patient, Doctor doctor, int hour, String diagnosis, double cost) {
        Appointment appointment = new Appointment(patient, doctor, LocalDate.of(2027, 1, 15),
                LocalTime.of(hour, 0), LocalTime.of(hour, 30), AppointmentStatus.COMPLETED);
        return new MedicalRecord(id, appointment, diagnosis, cost);
    }
}
