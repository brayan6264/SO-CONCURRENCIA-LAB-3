package edu.so.lab.infrastructure.persistence;

import java.sql.Connection;
import java.sql.SQLException;

/** Unidad de trabajo JDBC que se ejecuta dentro de una transaccion. */
@FunctionalInterface
public interface SqlWork<T> {

    T execute(Connection connection) throws SQLException;
}
