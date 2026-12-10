package edu.so.lab.domain.model;

import java.util.Objects;

/** Registro de la tabla input reclamado por un worker. */
public record Task(long id, String description) {

    public Task {
        Objects.requireNonNull(description, "description");
    }
}
