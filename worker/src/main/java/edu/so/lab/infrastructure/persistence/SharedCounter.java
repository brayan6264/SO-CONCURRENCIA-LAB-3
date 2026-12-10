package edu.so.lab.infrastructure.persistence;

import java.sql.Connection;
import java.sql.SQLException;

/** Contador global de procesados, actualizado con lectura-modificacion-escritura. */
interface SharedCounter {

    void increment(Connection connection) throws SQLException;
}
