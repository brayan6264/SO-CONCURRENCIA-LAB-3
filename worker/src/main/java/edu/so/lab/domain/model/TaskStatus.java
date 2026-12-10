package edu.so.lab.domain.model;

/** Ciclo de vida de un registro de entrada: pending -> in_process -> processed. */
public enum TaskStatus {
    PENDING("pending"),
    IN_PROCESS("in_process"),
    PROCESSED("processed");

    private final String dbValue;

    TaskStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String dbValue() {
        return dbValue;
    }
}
