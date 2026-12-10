package edu.so.lab.infrastructure.filesystem;

/** Bitacora de solo-agregar en el volumen compartido por los contenedores. */
public interface Journal {

    void append(String line);
}
