package edu.so.lab.application.port.out;

import edu.so.lab.domain.model.Task;

import java.util.Optional;

/** Puerto de salida: reclamar en exclusiva el siguiente registro pendiente. */
public interface TaskClaimer {

    Optional<Task> claimNext(String workerId);
}
