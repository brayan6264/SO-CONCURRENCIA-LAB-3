package edu.so.lab.application.service;

import edu.so.lab.application.port.out.WorkerEventListener;
import edu.so.lab.domain.model.WorkerEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Sujeto del patron Observer; seguro para hilos gracias a CopyOnWriteArrayList. */
public final class EventPublisher {

    private final List<WorkerEventListener> listeners = new CopyOnWriteArrayList<>();

    public EventPublisher subscribe(WorkerEventListener listener) {
        listeners.add(listener);
        return this;
    }

    public void publish(WorkerEvent event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }
}
