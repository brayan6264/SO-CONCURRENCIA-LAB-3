package edu.so.lab.application.port.out;

import edu.so.lab.domain.model.WorkerEvent;

/** Puerto de salida tipo Observer: recibe los eventos del worker. */
@FunctionalInterface
public interface WorkerEventListener {

    void onEvent(WorkerEvent event);
}
