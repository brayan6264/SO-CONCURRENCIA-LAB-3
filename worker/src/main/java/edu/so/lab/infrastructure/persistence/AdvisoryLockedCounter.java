package edu.so.lab.infrastructure.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Decorador: envuelve la seccion critica con pg_advisory_xact_lock, un mutex
 * distribuido entre contenedores que PostgreSQL libera solo al terminar la transaccion.
 */
final class AdvisoryLockedCounter implements SharedCounter {

    private static final long STATS_LOCK_KEY = 42L;

    private final SharedCounter delegate;

    AdvisoryLockedCounter(SharedCounter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void increment(Connection connection) throws SQLException {
        try (PreparedStatement lock = connection.prepareStatement(
                "SELECT pg_advisory_xact_lock(?)")) {
            lock.setLong(1, STATS_LOCK_KEY);
            lock.execute();
        }
        delegate.increment(connection);
    }
}
