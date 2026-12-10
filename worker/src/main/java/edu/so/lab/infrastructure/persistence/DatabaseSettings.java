package edu.so.lab.infrastructure.persistence;

import java.util.Properties;

/** Parametros de conexion a PostgreSQL; applicationName identifica al worker en pg_stat_activity. */
public record DatabaseSettings(String url, String user, String password, String applicationName) {

    Properties toProperties() {
        Properties properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("ApplicationName", applicationName);
        return properties;
    }
}
