package ua.clinic.repository;

import ua.clinic.model.MedicalRecord;
import ua.clinic.model.Specialization;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MedicalRecordRepository extends GenericRepository<MedicalRecord> {

    public MedicalRecordRepository() {
        super(MedicalRecord.class, MedicalRecord::recordId);
    }

    public List<MedicalRecord> sortByCostDesc() {
        return findAllSorted(Comparator.<MedicalRecord>naturalOrder().reversed(), "cost desc");
    }

    public List<MedicalRecord> sortByDiagnosisThenCostDesc() {
        Comparator<MedicalRecord> byCost = Comparator.comparingDouble(MedicalRecord::treatmentCost);
        return findAllSorted(
                Comparator.comparing(MedicalRecord::diagnosis).thenComparing(byCost.reversed()),
                "diagnosis, cost desc");
    }

    public List<MedicalRecord> findByDiagnosis(String part) {
        return logSearch("diagnosis contains '" + part + "'", byDiagnosis(part).sorted().toList());
    }

    public List<MedicalRecord> findByCostRange(double min, double max) {
        return logSearch("cost " + min + ".." + max,
                stream().filter(r -> r.treatmentCost() >= min && r.treatmentCost() <= max).sorted().toList());
    }

    public List<MedicalRecord> findByDiagnosisAndMinCost(String part, double min) {
        return logSearch("diagnosis '" + part + "' and cost >= " + min,
                byDiagnosis(part).filter(r -> r.treatmentCost() >= min).sorted().toList());
    }

    public Optional<MedicalRecord> findFirstByDiagnosis(String part) {
        Optional<MedicalRecord> result = byDiagnosis(part).sorted().findFirst();
        logSearch("first diagnosis match '" + part + "'", result.stream().toList());
        return result;
    }

    public Map<Specialization, List<MedicalRecord>> groupBySpecialization() {
        return stream().collect(Collectors.groupingBy(MedicalRecordRepository::specializationOf));
    }

    public Map<Specialization, Double> averageCostBySpecialization() {
        return stream().collect(Collectors.groupingBy(
                MedicalRecordRepository::specializationOf,
                Collectors.averagingDouble(MedicalRecord::treatmentCost)));
    }

    public DoubleSummaryStatistics costStatistics() {
        return stream().mapToDouble(MedicalRecord::treatmentCost).summaryStatistics();
    }

    public double totalCost() {
        return stream().mapToDouble(MedicalRecord::treatmentCost).sum();
    }

    private Stream<MedicalRecord> byDiagnosis(String part) {
        String needle = part.toLowerCase(Locale.ROOT);
        return stream().filter(r -> r.diagnosis().toLowerCase(Locale.ROOT).contains(needle));
    }

    private static Specialization specializationOf(MedicalRecord record) {
        return record.appointment().getDoctor().specialization();
    }
}
