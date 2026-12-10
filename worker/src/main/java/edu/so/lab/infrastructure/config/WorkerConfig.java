package edu.so.lab.infrastructure.config;

import edu.so.lab.infrastructure.persistence.ConcurrencyMode;
import edu.so.lab.infrastructure.persistence.DatabaseSettings;

import java.nio.file.Path;
import java.time.Duration;

/** Configuracion inmutable del worker, construida con el patron Builder. */
public record WorkerConfig(String workerId, int threads, int maxConnections,
                           ConcurrencyMode mode, DatabaseSettings database,
                           Path sharedDir, Duration minWork, Duration maxWork) {

    public static WorkerConfigBuilder builder() {
        return new WorkerConfigBuilder();
    }
}
