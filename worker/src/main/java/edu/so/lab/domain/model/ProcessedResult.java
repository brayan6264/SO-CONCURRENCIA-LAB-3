package edu.so.lab.domain.model;

import java.util.Objects;

/** Resultado del procesamiento que se persiste en la tabla compartida result. */
public record ProcessedResult(long taskId, String workerId, String content) {

    public ProcessedResult {
        Objects.requireNonNull(workerId, "workerId");
        Objects.requireNonNull(content, "content");
    }
}
