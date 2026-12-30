package utilities;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** Keeps each TestNG suite's Allure results separate from previous runs. */
public final class AllureRunResults {
    private AllureRunResults() {
    }

    public static void prepare() {
        Path root = Path.of("").toAbsolutePath().normalize();
        while (root != null && !Files.isRegularFile(root.resolve("pom.xml"))) {
            root = root.getParent();
        }
        if (root == null) {
            throw new IllegalStateException("Cannot locate the Maven project directory for Allure results");
        }

        Path results = root.resolve("target/allure-results");
        try {
            if (Files.isDirectory(results)) {
                boolean hasResults;
                try (var files = Files.list(results)) {
                    hasResults = files.findAny().isPresent();
                }
                if (hasResults) {
                    Path archive = root.resolve("target/allure-history");
                    Files.createDirectories(archive);
                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
                    Files.move(results, archive.resolve(timestamp + "-" + UUID.randomUUID().toString().substring(0, 8)));
                }
            }
            Files.createDirectories(results);
            System.setProperty("allure.results.directory", results.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Could not prepare Allure results at " + results, e);
        }
    }
}
