package edu.so.lab.infrastructure.persistence;

import edu.so.lab.application.port.out.TaskClaimer;
import edu.so.lab.domain.model.Task;
import edu.so.lab.domain.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Optional;

/**
 * Estrategia INSEGURA (solo para el analisis): lee sin lock y actualiza despues.
 * Entre el SELECT y el UPDATE hay una ventana critica en la que otros workers
 * leen el mismo registro, provocando procesamiento y resultados duplicados.
 */
public final class UnsafeTaskClaimer implements TaskClaimer {

    private static final String SELECT_SQL =
            "SELECT id, description FROM input WHERE status = ? ORDER BY id LIMIT 1";
    private static final String MARK_SQL =
            "UPDATE input SET status = ?, worker_identifier = ? WHERE id = ?";

    private final TransactionTemplate transactions;
    private final Duration raceWindow;

    public UnsafeTaskClaimer(TransactionTemplate transactions, Duration raceWindow) {
        this.transactions = transactions;
        this.raceWindow = raceWindow;
    }

    @Override
    public Optional<Task> claimNext(String workerId) {
        Optional<Task> task = transactions.inTransaction(UnsafeTaskClaimer::readPending);
        task.ifPresent(found -> {
            Pause.of(raceWindow);
            transactions.inTransaction(connection -> TaskStatusUpdater.mark(connection,
                    MARK_SQL, TaskStatus.IN_PROCESS, workerId, found.id()));
        });
        return task;
    }

    private static Optional<Task> readPending(Connection connection) throws SQLException {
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
