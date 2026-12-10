package edu.so.lab.application;

import edu.so.lab.application.port.out.ResultRecorder;
import edu.so.lab.application.port.out.TaskClaimer;
import edu.so.lab.application.service.EventPublisher;
import edu.so.lab.application.service.TaskWorkflow;
import edu.so.lab.application.service.WorkerReport;
import edu.so.lab.application.service.WorkerService;
import edu.so.lab.domain.model.Task;
import edu.so.lab.domain.service.TextAnalysisProcessor;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Verifica con fakes en memoria que varios hilos no procesan dos veces un registro. */
class WorkerServiceTest {

    private static final int TASKS = 500;

    @Test
    void everyTaskIsProcessedExactlyOnceByConcurrentThreads() {
        ConcurrentLinkedQueue<Task> queue = new ConcurrentLinkedQueue<>();
        LongStream.rangeClosed(1, TASKS).forEach(id -> queue.add(new Task(id, "t" + id)));
        Set<Long> recorded = ConcurrentHashMap.newKeySet();
        AtomicLong sequence = new AtomicLong();
        TaskClaimer claimer = workerId -> Optional.ofNullable(queue.poll());
        ResultRecorder recorder = result -> {
            recorded.add(result.taskId());
            return sequence.incrementAndGet();
        };
        TaskWorkflow workflow = new TaskWorkflow(claimer, new TextAnalysisProcessor(),
                recorder, new EventPublisher());

        WorkerReport report = new WorkerService("w-test", 8, workflow,
                new EventPublisher(), r -> { }).run();

        assertEquals(TASKS, report.processed());
        assertEquals(TASKS, recorded.size());
        assertEquals(0, report.failed());
    }
}
