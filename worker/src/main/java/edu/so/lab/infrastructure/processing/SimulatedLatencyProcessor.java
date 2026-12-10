package edu.so.lab.infrastructure.processing;

import edu.so.lab.domain.model.ProcessedResult;
import edu.so.lab.domain.model.Task;
import edu.so.lab.domain.service.TaskProcessor;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/** Decorador que simula carga de CPU/E-S para que la concurrencia sea observable. */
public final class SimulatedLatencyProcessor implements TaskProcessor {

    private final TaskProcessor delegate;
    private final Duration min;
    private final Duration max;

    public SimulatedLatencyProcessor(TaskProcessor delegate, Duration min, Duration max) {
        this.delegate = delegate;
        this.min = min;
        this.max = max;
    }

    @Override
    public ProcessedResult process(Task task, String workerId) {
        sleepRandomly();
        return delegate.process(task, workerId);
    }

    private void sleepRandomly() {
        long millis = ThreadLocalRandom.current().nextLong(min.toMillis(), max.toMillis() + 1);
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
