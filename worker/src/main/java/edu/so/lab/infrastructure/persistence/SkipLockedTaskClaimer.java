package edu.so.lab.infrastructure.persistence;

import edu.so.lab.application.port.out.TaskClaimer;
import edu.so.lab.domain.model.Task;
import edu.so.lab.domain.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Estrategia SEGURA: SELECT ... FOR UPDATE SKIP LOCKED toma un lock de fila exclusivo
 * y salta las filas ya bloqueadas por otros workers; el cambio a in_process se hace
 * en la misma transaccion, por lo que ningun registro se entrega dos veces.
 */
public final class SkipLockedTaskClaimer implements TaskClaimer {

    private static final String SELECT_SQL = """
            SELECT id, description FROM input
            WHERE status = ? ORDER BY id LIMIT 1
            FOR UPDATE SKIP LOCKED""";
    private static final String MARK_SQL =
            "UPDATE input SET status = ?, worker_identifier = ? WHERE id = ?";

    private final TransactionTemplate transactions;

    public SkipLockedTaskClaimer(TransactionTemplate transactions) {
        this.transactions = transactions;
    }

    @Override
    public Optional<Task> claimNext(String workerId) {
        return transactions.inTransaction(connection -> claim(connection, workerId));
    }

    private static Optional<Task> claim(Connection connection, String workerId)
            throws SQLException {
        Optional<Task> task = lockNextPending(connection);
        if (task.isPresent()) {
            TaskStatusUpdater.mark(connection, MARK_SQL, TaskStatus.IN_PROCESS,
                    workerId, task.get().id());
        }
        return task;
    }

    private static Optional<Task> lockNextPending(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_SQL)) {
            statement.setString(1, TaskStatus.PENDING.dbValue());
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next()
                        ? Optional.of(new Task(rows.getLong(1), rows.getString(2)))
                        : Optional.empty();
            }
        }
    }
}
