package ua.clinic.repository;

import ua.clinic.model.Patient;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PatientRepository extends GenericRepository<Patient> {

    public PatientRepository() {
        super(Patient.class, Patient::nationalId);
    }

    public List<Patient> sortByBirthDate() {
        return findAllSorted(
                Comparator.comparing(Patient::birthDate).thenComparing(Patient::nationalId), "birth date");
    }

    public List<Patient> sortByYearDescThenName() {
        Comparator<Patient> byYear = Comparator.comparingInt(p -> p.birthDate().getYear());
        return findAllSorted(
                byYear.reversed().thenComparing(Patient::fullName), "birth year desc, name");
    }

    public List<Patient> findByName(String part) {
        return logSearch("name contains '" + part + "'", byName(part).sorted().toList());
    }

    public List<Patient> findByBirthDateRange(LocalDate from, LocalDate to) {
        return logSearch("birth date " + from + ".." + to,
                stream().filter(p -> isBetween(p, from, to)).sorted().toList());
    }

    public List<Patient> findByNameAndBirthDateRange(String part, LocalDate from, LocalDate to) {
        return logSearch("name '" + part + "' and birth date " + from + ".." + to,
                byName(part).filter(p -> isBetween(p, from, to)).sorted().toList());
    }

    public Optional<Patient> findFirstByName(String part) {
        Optional<Patient> result = byName(part).sorted().findFirst();
        logSearch("first name match '" + part + "'", result.stream().toList());
        return result;
    }

    public List<Integer> findBirthYears() {
        return logSearch("distinct birth years",
                stream().map(p -> p.birthDate().getYear()).distinct().sorted().toList());
    }

    public List<Patient> findYoungest(int count) {
        return logSearch("youngest " + count,
                stream().sorted(Comparator.comparing(Patient::birthDate).reversed()).limit(count).toList());
    }

    public Map<Integer, List<Patient>> groupByBirthYear() {
        return stream().collect(Collectors.groupingBy(
                p -> p.birthDate().getYear(), TreeMap::new, Collectors.toList()));
    }

    private Stream<Patient> byName(String part) {
        String needle = part.toLowerCase(Locale.ROOT);
        return stream().filter(p -> p.fullName().toLowerCase(Locale.ROOT).contains(needle));
    }

    private static boolean isBetween(Patient patient, LocalDate from, LocalDate to) {
        return !patient.birthDate().isBefore(from) && !patient.birthDate().isAfter(to);
    }
}
