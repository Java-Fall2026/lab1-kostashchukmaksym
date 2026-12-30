package ua.clinic.repository;

import ua.clinic.model.Patient;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

public class SearchBenchmark {

    private static final int SIZE = 100_000;
    private static final int WARMUP = 200;
    private static final int SAMPLES = 21;
    private static final int BATCH = 50;

    private static int found;

    public static void main(String[] args) {
        System.setProperty("LOG_LEVEL", "OFF");
        IdentityExtractor<Patient> extractor = Patient::nationalId;
        GenericRepository<Patient> repository = new GenericRepository<>(Patient.class, extractor);
        for (int i = 0; i < SIZE; i++) {
            repository.add(new Patient("MC-" + i, "Patient " + i, LocalDate.of(2000, 1, 1)));
        }
        List<Patient> list = repository.findAll();

        String[] names = {"Перший", "Останній", "Відсутній"};
        String[] identities = {"MC-0", "MC-" + (SIZE - 1), "MC-NONE"};

        System.out.println("| Сценарій | Map, нс | List, нс |");
        System.out.println("|---|---|---|");
        for (int i = 0; i < names.length; i++) {
            String identity = identities[i];
            double map = median(() -> repository.findByIdentity(identity));
            double linear = median(() -> linearSearch(list, identity, extractor));
            System.out.printf(Locale.US, "| %s | %.0f | %.0f |%n", names[i], map, linear);
        }
        System.out.println("Знайдено за всі запуски: " + found);
    }

    private static double median(Supplier<Optional<Patient>> search) {
        for (int i = 0; i < WARMUP; i++) {
            run(search);
        }
        long[] times = new long[SAMPLES];
        for (int i = 0; i < SAMPLES; i++) {
            long start = System.nanoTime();
            run(search);
            times[i] = System.nanoTime() - start;
        }
        Arrays.sort(times);
        return (double) times[SAMPLES / 2] / BATCH;
    }

    private static void run(Supplier<Optional<Patient>> search) {
        for (int i = 0; i < BATCH; i++) {
            if (search.get().isPresent()) {
                found++;
            }
        }
    }

    private static <E> Optional<E> linearSearch(
            List<E> items, String identity, IdentityExtractor<E> extractor) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
