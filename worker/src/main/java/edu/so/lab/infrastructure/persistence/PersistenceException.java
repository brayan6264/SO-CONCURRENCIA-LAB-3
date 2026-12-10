package edu.so.lab.infrastructure.persistence;

/** Error de infraestructura de persistencia, no verificado. */
public final class PersistenceException extends RuntimeException {

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
