package edu.so.lab.application.service;

import edu.so.lab.application.port.out.ResultRecorder;
import edu.so.lab.application.port.out.TaskClaimer;
import edu.so.lab.domain.model.ProcessedResult;
import edu.so.lab.domain.model.Task;
import edu.so.lab.domain.model.WorkerEvent;
import edu.so.lab.domain.model.WorkerEvent.Type;
import edu.so.lab.domain.service.TaskProcessor;

/** Un paso del ciclo: reclamar, procesar y registrar un unico registro. */
public final class TaskWorkflow {

    private final TaskClaimer claimer;
    private final TaskProcessor processor;
    private final ResultRecorder recorder;
    private final EventPublisher events;

    public TaskWorkflow(TaskClaimer claimer, TaskProcessor processor,
                        ResultRecorder recorder, EventPublisher events) {
        this.claimer = claimer;
        this.processor = processor;
        this.recorder = recorder;
        this.events = events;
    }

    /** @return false cuando ya no quedan registros pendientes. */
    public boolean processNext(String workerId) {
        return claimer.claimNext(workerId)
                .map(task -> handle(task, workerId))
                .orElse(false);
    }

    private boolean handle(Task task, String workerId) {
        events.publish(WorkerEvent.of(Type.CLAIMED, workerId, task.id(), task.description()));
        ProcessedResult result = processor.process(task, workerId);
        long resultId = recorder.record(result);
        events.publish(WorkerEvent.of(Type.RECORDED, workerId, task.id(),
                "result_id=%d %s".formatted(resultId, result.content())));
        return true;
    }
}
