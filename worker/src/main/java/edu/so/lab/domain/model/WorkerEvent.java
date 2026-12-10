package edu.so.lab.domain.model;

import java.time.Instant;

/** Hecho observable del ciclo de trabajo, usado como evidencia de concurrencia. */
public record WorkerEvent(Type type, String workerId, String thread,
                          long taskId, String detail, Instant at) {

    public enum Type { STARTED, CLAIMED, RECORDED, FAILED, FINISHED }

    public static WorkerEvent of(Type type, String workerId, long taskId, String detail) {
        return new WorkerEvent(type, workerId, Thread.currentThread().getName(),
                taskId, detail, Instant.now());
    }
}
