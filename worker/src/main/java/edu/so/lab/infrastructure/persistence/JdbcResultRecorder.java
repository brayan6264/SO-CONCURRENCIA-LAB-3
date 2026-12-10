package edu.so.lab.infrastructure.persistence;

import edu.so.lab.application.port.out.ResultRecorder;
import edu.so.lab.domain.model.ProcessedResult;
import edu.so.lab.domain.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Inserta el resultado, marca el input como processed y actualiza el contador global
 * en UNA transaccion corta. El id lo genera la BD (SERIAL) y se recupera con RETURNING.
 */
public final class JdbcResultRecorder implements ResultRecorder {

    private static final String INSERT_SQL = """
            INSERT INTO result (input_id, worker_identifier, result)
            VALUES (?, ?, ?) RETURNING id""";
    private static final String MARK_SQL =
            "UPDATE input SET status = ?, worker_identifier = ? WHERE id = ?";

    private final TransactionTemplate transactions;
    private final SharedCounter counter;

    JdbcResultRecorder(TransactionTemplate transactions, SharedCounter counter) {
        this.transactions = transactions;
        this.counter = counter;
    }

    @Override
    public long record(ProcessedResult result) {
        return transactions.inTransaction(connection -> {
            long id = insert(connection, result);
            TaskStatusUpdater.mark(connection, MARK_SQL, TaskStatus.PROCESSED,
                    result.workerId(), result.taskId());
            counter.increment(connection);
            return id;
        });
    }

    private static long insert(Connection connection, ProcessedResult result)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            statement.setLong(1, result.taskId());
            statement.setString(2, result.workerId());
            statement.setString(3, result.content());
            try (ResultSet keys = statement.executeQuery()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }
}
