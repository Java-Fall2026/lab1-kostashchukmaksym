package ua.clinic.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.clinic.exception.InvalidDataException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvLoader {

    private static final Logger log = LoggerFactory.getLogger(CsvLoader.class);

    private CsvLoader() {
    }

    public static <T> List<T> load(Path path, RowParser<T> parser) {
        List<T> result = new ArrayList<>();
        int skipped = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    T item = parser.parse(line, lineNumber);
                    result.add(item);
                    log.info("Created {}", item);
                } catch (InvalidDataException e) {
                    skipped++;
                    log.warn("Row skipped. {}", e.getMessage());
                }
            }
        } catch (IOException e) {
            log.error("Cannot read file {}", path, e);
        } finally {
            log.info("Finished reading {}: loaded {}, skipped {}", path, result.size(), skipped);
        }
        return result;
    }
}
