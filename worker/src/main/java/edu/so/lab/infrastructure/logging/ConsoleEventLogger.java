package edu.so.lab.infrastructure.logging;

import edu.so.lab.application.port.out.WorkerEventListener;
import edu.so.lab.domain.model.WorkerEvent;

import java.io.PrintStream;

/** Observer que imprime los eventos en stdout (visibles con podman logs). */
public final class ConsoleEventLogger implements WorkerEventListener {

    private final PrintStream out;

    public ConsoleEventLogger(PrintStream out) {
        this.out = out;
    }

    @Override
    public void onEvent(WorkerEvent event) {
        out.println(EventFormatter.format(event));
    }
}
