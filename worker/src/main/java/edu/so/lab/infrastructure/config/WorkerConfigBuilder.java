package edu.so.lab.infrastructure.config;

import edu.so.lab.infrastructure.persistence.ConcurrencyMode;
import edu.so.lab.infrastructure.persistence.DatabaseSettings;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Builder con valores por defecto sensatos, alimentado por variables de entorno. */
public final class WorkerConfigBuilder {

    private final Map<String, String> source = new HashMap<>();

    WorkerConfigBuilder() {
    }

    public WorkerConfigBuilder from(Map<String, String> environment) {
        source.putAll(environment);
        return this;
    }

    public WorkerConfigBuilder with(String key, String value) {
        source.put(key, value);
        return this;
    }

    public WorkerConfig build() {
        String workerId = text("WORKER_ID", "worker-local");
        return new WorkerConfig(
                workerId,
                number("WORKER_THREADS", 3),
                number("DB_MAX_CONNECTIONS", 2),
                ConcurrencyMode.valueOf(text("CONCURRENCY_MODE", "SAFE").toUpperCase()),
                new DatabaseSettings(text("DB_URL", "jdbc:postgresql://localhost:5432/lab"),
                        text("DB_USER", "lab"), text("DB_PASSWORD", "lab"), workerId),
                Path.of(text("SHARED_DIR", "/shared")),
                Duration.ofMillis(number("WORK_MIN_MS", 100)),
                Duration.ofMillis(number("WORK_MAX_MS", 300)));
    }

    private String text(String key, String fallback) {
        String value = source.get(key);
        return value == null || value.isBlank() ? fallback : value.strip();
    }

    private int number(String key, int fallback) {
        int value = Integer.parseInt(text(key, String.valueOf(fallback)));
        if (value <= 0) {
            throw new IllegalArgumentException(Objects.requireNonNull(key) + " debe ser > 0");
        }
        return value;
    }
}
