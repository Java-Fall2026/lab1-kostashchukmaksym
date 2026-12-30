package ua.clinic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.clinic.model.Appointment;
import ua.clinic.model.AppointmentStatus;
import ua.clinic.model.Doctor;
import ua.clinic.model.MedicalRecord;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;
import ua.clinic.repository.MedicalRecordRepository;
import ua.clinic.repository.PatientRepository;
import ua.clinic.repository.SortOrder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainRepositoryTest {

    private final Patient ann = new Patient("P-3", "Ann Lee", LocalDate.of(1990, 5, 1));
    private final Patient bob = new Patient("P-1", "Bob Ray", LocalDate.of(2000, 1, 1));
    private final Patient cat = new Patient("P-2", "Cat Fox", LocalDate.of(1990, 2, 1));
    private final MedicalRecord cheap = record("R-1", Specialization.CARDIOLOGY, "Flu", 100.20);
    private final MedicalRecord middle = record("R-2", Specialization.CARDIOLOGY, "Flu", 100.70);
    private final MedicalRecord costly = record("R-3", Specialization.DENTISTRY, "Caries", 900);

    private PatientRepository patients;
    private MedicalRecordRepository records;

    @BeforeEach
    void setUp() {
        patients = new PatientRepository();
        patients.addAll(List.of(cat, ann, bob));
        records = new MedicalRecordRepository();
        records.addAll(List.of(costly, middle, cheap));
    }

    @Test
    @DisplayName("Natural order sorts patients by name")
    void sortsNaturally() {
        List<Patient> list = new ArrayList<>(patients.findAll());
        Collections.sort(list);
        assertEquals(List.of(ann, bob, cat), list);
    }

    @Test
    @DisplayName("Multi-level comparator uses the second key for equal years")
    void sortsByTwoKeys() {
        assertEquals(List.of(bob, ann, cat), patients.sortByYearDescThenName());
        assertEquals(List.of(costly, middle, cheap), records.sortByDiagnosisThenCostDesc());
    }

    @Test
    @DisplayName("ASC and DESC identity order are reversed")
    void sortsByIdentity() {
        List<Patient> ascending = new ArrayList<>(patients.findAllSortedByIdentity(SortOrder.ASC));
        assertEquals(List.of(bob, cat, ann), ascending);
        Collections.reverse(ascending);
        assertEquals(ascending, patients.findAllSortedByIdentity(SortOrder.DESC));
    }

    @Test
    @DisplayName("Costs that differ by less than one are ordered correctly")
    void comparesFractions() {
        assertTrue(cheap.compareTo(middle) < 0);
        assertEquals(List.of(costly, middle, cheap), records.sortByCostDesc());
    }

    @Test
    @DisplayName("TreeSet drops an element that the comparator treats as equal")
    void treeSetUsesComparator() {
        TreeSet<MedicalRecord> set = new TreeSet<>(Comparator.comparing(MedicalRecord::diagnosis));
        set.add(cheap);
        set.add(middle);
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("Text search finds partial matches")
    void searchesByText() {
        assertEquals(List.of(ann), patients.findByName("lee"));
        assertEquals(List.of(cheap, middle), records.findByDiagnosis("flu"));
    }

    @Test
    @DisplayName("Range search excludes values outside the bounds")
    void searchesByRange() {
        assertEquals(List.of(ann, cat),
                patients.findByBirthDateRange(LocalDate.of(1990, 1, 1), LocalDate.of(1990, 12, 31)));
        assertEquals(List.of(middle), records.findByCostRange(100.5, 800));
    }

    @Test
    @DisplayName("Both conditions must match")
    void searchesByTwoConditions() {
        assertEquals(List.of(middle), records.findByDiagnosisAndMinCost("flu", 100.5));
        assertEquals(List.of(ann), patients.findByNameAndBirthDateRange(
                "ann", LocalDate.of(1980, 1, 1), LocalDate.of(1995, 1, 1)));
    }

    @Test
    @DisplayName("Youngest and distinct years searches work")
    void searchesYearsAndYoungest() {
        assertEquals(List.of(1990, 2000), patients.findBirthYears());
        assertEquals(List.of(bob), patients.findYoungest(1));
    }

    @Test
    @DisplayName("Single object search returns an empty Optional")
    void returnsEmptyOptional() {
        assertTrue(patients.findFirstByName("nobody").isEmpty());
        assertTrue(records.findFirstByDiagnosis("nothing").isEmpty());
    }

    @Test
    @DisplayName("Grouping creates the expected groups")
    void groups() {
        assertEquals(2, records.groupBySpecialization().size());
        assertEquals(2, records.groupBySpecialization().get(Specialization.CARDIOLOGY).size());
        assertEquals(2, patients.groupByBirthYear().get(1990).size());
        assertEquals(100.45, records.averageCostBySpecialization().get(Specialization.CARDIOLOGY), 0.001);
    }

    @Test
    @DisplayName("Aggregation of an empty repository gives zero")
    void aggregatesEmpty() {
        MedicalRecordRepository empty = new MedicalRecordRepository();
        assertEquals(0, empty.totalCost());
        assertEquals(0, empty.costStatistics().getCount());
    }

    @Test
    @DisplayName("A consumed stream cannot be reused")
    void rejectsReusedStream() {
        Stream<Patient> stream = patients.stream();
        stream.count();
        assertThrows(IllegalStateException.class, stream::count);
    }

    private static MedicalRecord record(String id, Specialization specialization, String diagnosis, double cost) {
        Patient patient = new Patient("P-9", "Test Patient", LocalDate.of(1980, 1, 1));
        Doctor doctor = new Doctor("L-1", "Test Doctor", specialization);
        Appointment appointment = new Appointment(patient, doctor, LocalDate.of(2027, 1, 15),
                LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentStatus.COMPLETED);
        return new MedicalRecord(id, appointment, diagnosis, cost);
    }
}
