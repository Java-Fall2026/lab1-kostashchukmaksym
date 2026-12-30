package ua.clinic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.clinic.model.Doctor;
import ua.clinic.model.Patient;
import ua.clinic.model.Specialization;
import ua.clinic.repository.DuplicateIdentityException;
import ua.clinic.repository.GenericRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericRepositoryTest {

    private final Patient patient = new Patient("MC-1", "Ann Lee", LocalDate.of(2000, 1, 1));
    private GenericRepository<Patient> repository;

    @BeforeEach
    void setUp() {
        repository = new GenericRepository<>(Patient.class, Patient::nationalId);
        repository.add(patient);
    }

    @Test
    @DisplayName("Added item is found by identity")
    void findsAddedItem() {
        assertEquals(patient, repository.findByIdentity("MC-1").orElseThrow());
    }

    @Test
    @DisplayName("Unknown identity gives an empty Optional")
    void returnsEmptyForUnknownIdentity() {
        assertTrue(repository.findByIdentity("NONE").isEmpty());
    }

    @Test
    @DisplayName("Second add throws DuplicateIdentityException")
    void rejectsDuplicate() {
        DuplicateIdentityException e = assertThrows(DuplicateIdentityException.class,
                () -> repository.add(patient));
        assertTrue(e.getMessage().contains("MC-1"));
        assertTrue(e.getMessage().contains("Patient"));
    }

    @Test
    @DisplayName("addIfAbsent returns false and keeps the size")
    void ignoresDuplicate() {
        assertFalse(repository.addIfAbsent(patient));
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("Remove works for present and absent items")
    void removesByIdentity() {
        assertTrue(repository.removeByIdentity("MC-1"));
        assertFalse(repository.removeByIdentity("MC-1"));
        assertEquals(0, repository.size());
    }

    @Test
    @DisplayName("Result of findAll cannot change the repository")
    void protectsInternalState() {
        List<Patient> all = repository.findAll();
        assertThrows(UnsupportedOperationException.class, all::clear);
        assertEquals(1, repository.size());
    }

    @Test
    @DisplayName("The same class works with another type")
    void worksWithDoctors() {
        GenericRepository<Doctor> doctors = new GenericRepository<>(Doctor.class, Doctor::licenseNumber);
        doctors.addAll(List.of(new Doctor("LIC-1", "Bob Ray", Specialization.NEUROLOGY)));
        assertTrue(doctors.findByIdentity("LIC-1").isPresent());
    }

    @Test
    @DisplayName("Null item and blank identity are rejected")
    void rejectsInvalidItems() {
        assertThrows(IllegalArgumentException.class, () -> repository.add(null));
        GenericRepository<String> strings = new GenericRepository<>(String.class, s -> s);
        assertThrows(IllegalArgumentException.class, () -> strings.add(" "));
    }

    @Test
    @DisplayName("copyTo accepts a collection of a supertype")
    void copiesToSupertypeCollection() {
        List<Record> target = new ArrayList<>();
        repository.copyTo(target);
        assertEquals(List.of(patient), target);
    }
}
