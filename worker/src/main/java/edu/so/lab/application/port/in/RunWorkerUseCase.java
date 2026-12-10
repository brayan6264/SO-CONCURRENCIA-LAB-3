package edu.so.lab.application.port.in;

import edu.so.lab.application.service.WorkerReport;

/** Puerto de entrada: ejecutar el worker hasta agotar los registros pendientes. */
public interface RunWorkerUseCase {

    WorkerReport run();
}
