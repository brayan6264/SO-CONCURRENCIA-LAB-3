package edu.so.lab.infrastructure.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.Semaphore;

/**
 * Ejecuta transacciones cortas y atomicas (commit o rollback completo).
 * Un semaforo contador acota las conexiones simultaneas que abre el contenedor,
 * de modo que N hilos compiten por un recurso limitado (problema clasico de SO).
 */
public final class TransactionTemplate {

    private final DatabaseSettings settings;
    private final Semaphore connectionPermits;

    public TransactionTemplate(DatabaseSettings settings, int maxConnections) {
        this.settings = settings;
        this.connectionPermits = new Semaphore(maxConnections, true);
    }

    public <T> T inTransaction(SqlWork<T> work) {
        connectionPermits.acquireUninterruptibly();
        try (Connection connection = open()) {
            return executeAtomically(connection, work);
        } catch (SQLException e) {
            throw new PersistenceException("Fallo de transaccion", e);
        } finally {
            connectionPermits.release();
        }
    }

    private Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(
                settings.url(), settings.toProperties());
        connection.setAutoCommit(false);
        return connection;
    }

    private static <T> T executeAtomically(Connection connection, SqlWork<T> work)
            throws SQLException {
        try {
            T value = work.execute(connection);
            connection.commit();
            return value;
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        }
    }
}
