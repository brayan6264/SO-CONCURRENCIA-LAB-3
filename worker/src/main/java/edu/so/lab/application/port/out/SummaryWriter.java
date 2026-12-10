package edu.so.lab.application.port.out;

import edu.so.lab.application.service.WorkerReport;

/** Puerto de salida: publicar el resumen final del worker en almacenamiento compartido. */
public interface SummaryWriter {

    void write(WorkerReport report);
}
