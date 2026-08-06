package ar.edu.utn.frba;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DotenvApplicationContextInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String PROPERTY_SOURCE_NAME = "localDotenv";
    private static final List<Path> CANDIDATE_PATHS = List.of(
            Paths.get(".env"),
            Paths.get("..", ".env")
    );

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        Map<String, Object> dotenvProperties = loadDotenvProperties();
        if (dotenvProperties.isEmpty()) {
            return;
        }

        applicationContext.getEnvironment().getPropertySources()
                .addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, dotenvProperties));
    }

    private Map<String, Object> loadDotenvProperties() {
        for (Path candidatePath : CANDIDATE_PATHS) {
            Path normalizedPath = candidatePath.toAbsolutePath().normalize();
            if (!Files.exists(normalizedPath) || !Files.isRegularFile(normalizedPath)) {
                continue;
            }

            try {
                return parseDotenv(normalizedPath);
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer el archivo .env: " + normalizedPath, e);
            }
        }

        return Map.of();
    }

    private Map<String, Object> parseDotenv(Path dotenvPath) throws IOException {
        Map<String, Object> properties = new LinkedHashMap<>();

        for (String rawLine : Files.readAllLines(dotenvPath, StandardCharsets.UTF_8)) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            int separatorIndex = line.indexOf('=');
            if (separatorIndex <= 0) {
                continue;
            }

            String key = line.substring(0, separatorIndex).trim();
            String value = line.substring(separatorIndex + 1).trim();
            if (!key.isEmpty()) {
                properties.put(key, stripOptionalQuotes(value));
            }
        }

        return properties;
    }

    private String stripOptionalQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
