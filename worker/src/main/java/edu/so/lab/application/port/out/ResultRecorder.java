package edu.so.lab.application.port.out;

import edu.so.lab.domain.model.ProcessedResult;

/** Puerto de salida: persistir el resultado; devuelve el id autoincremental de la BD. */
public interface ResultRecorder {

    long record(ProcessedResult result);
}
