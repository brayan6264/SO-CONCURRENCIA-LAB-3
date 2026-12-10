package edu.so.lab.application.service;

import edu.so.lab.application.port.in.RunWorkerUseCase;
import edu.so.lab.application.port.out.SummaryWriter;
import edu.so.lab.domain.model.WorkerEvent;
import edu.so.lab.domain.model.WorkerEvent.Type;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/** Lanza varios hilos dentro del contenedor que consumen la cola compartida. */
public final class WorkerService implements RunWorkerUseCase {

    private static final int MAX_FAILURES = 5;

    private final String workerId;
    private final int threads;
    private final TaskWorkflow workflow;
    private final EventPublisher events;
    private final SummaryWriter summaryWriter;
    private final AtomicInteger processed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();

    public WorkerService(String workerId, int threads, TaskWorkflow workflow,
                         EventPublisher events, SummaryWriter summaryWriter) {
        this.workerId = workerId;
        this.threads = threads;
        this.workflow = workflow;
        this.events = events;
        this.summaryWriter = summaryWriter;
    }

    @Override
    public WorkerReport run() {
        Instant start = Instant.now();
        events.publish(WorkerEvent.of(Type.STARTED, workerId, 0, "threads=" + threads));
        CountDownLatch done = new CountDownLatch(threads);
        for (int i = 1; i <= threads; i++) {
            Thread.ofPlatform().name(workerId + "-t" + i).start(() -> consume(done));
        }
        awaitQuietly(done);
        WorkerReport report = new WorkerReport(workerId, processed.get(), failed.get(),
                Duration.between(start, Instant.now()));
        summaryWriter.write(report);
        events.publish(WorkerEvent.of(Type.FINISHED, workerId, 0, report.toString()));
        return report;
    }

    private void consume(CountDownLatch done) {
        try {
            while (processSafely()) {
                processed.incrementAndGet();
            }
        } finally {
            done.countDown();
        }
    }

    private boolean processSafely() {
        try {
            return workflow.processNext(workerId);
        } catch (RuntimeException e) {
            events.publish(WorkerEvent.of(Type.FAILED, workerId, 0, e.getMessage()));
            return failed.incrementAndGet() < MAX_FAILURES;
        }
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
