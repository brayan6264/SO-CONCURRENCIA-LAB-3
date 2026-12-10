package edu.so.lab.infrastructure.persistence;

import edu.so.lab.domain.model.TaskStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Utilidad compartida para cambiar el estado de un registro de input. */
final class TaskStatusUpdater {

    private TaskStatusUpdater() {
    }

    static int mark(Connection connection, String sql, TaskStatus status,
                    String workerId, long taskId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setString(2, workerId);
            statement.setLong(3, taskId);
            return statement.executeUpdate();
        }
    }
}
