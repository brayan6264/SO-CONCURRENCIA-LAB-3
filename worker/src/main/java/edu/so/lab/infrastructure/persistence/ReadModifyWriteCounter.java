package edu.so.lab.infrastructure.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Lee el total y escribe total + 1 SIN exclusion mutua: patron vulnerable a
 * actualizaciones perdidas (lost update). Base que el decorador protege con lock.
 */
final class ReadModifyWriteCounter implements SharedCounter {

    private static final String READ_SQL = "SELECT total_processed FROM stats WHERE id = 1";
    private static final String WRITE_SQL = "UPDATE stats SET total_processed = ? WHERE id = 1";

    @Override
    public void increment(Connection connection) throws SQLException {
        long current = read(connection);
        try (PreparedStatement statement = connection.prepareStatement(WRITE_SQL)) {
            statement.setLong(1, current + 1);
            statement.executeUpdate();
        }
    }

    private static long read(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(READ_SQL);
             ResultSet rows = statement.executeQuery()) {
            rows.next();
            return rows.getLong(1);
        }
    }
}
