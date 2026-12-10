package edu.so.lab.infrastructure.bootstrap;

import edu.so.lab.application.port.in.RunWorkerUseCase;
import edu.so.lab.application.service.EventPublisher;
import edu.so.lab.application.service.TaskWorkflow;
import edu.so.lab.application.service.WorkerService;
import edu.so.lab.domain.service.TaskProcessor;
import edu.so.lab.domain.service.TextAnalysisProcessor;
import edu.so.lab.infrastructure.config.WorkerConfig;
import edu.so.lab.infrastructure.filesystem.AtomicSummaryWriter;
import edu.so.lab.infrastructure.filesystem.FileLockJournal;
import edu.so.lab.infrastructure.filesystem.JournalEventListener;
import edu.so.lab.infrastructure.filesystem.MutexJournal;
import edu.so.lab.infrastructure.logging.ConsoleEventLogger;
import edu.so.lab.infrastructure.persistence.ConcurrencyControlFactory;
import edu.so.lab.infrastructure.persistence.TransactionTemplate;
import edu.so.lab.infrastructure.processing.SimulatedLatencyProcessor;

/** Raiz de composicion: unico lugar que conoce los adaptadores concretos (DIP). */
public final class WorkerAssembler {

    private static final String JOURNAL_FILE = "concurrent-journal.log";

    private WorkerAssembler() {
    }

    public static RunWorkerUseCase assemble(WorkerConfig config) {
        TransactionTemplate transactions =
                new TransactionTemplate(config.database(), config.maxConnections());
        ConcurrencyControlFactory controls =
                ConcurrencyControlFactory.forMode(config.mode(), transactions);
        EventPublisher events = buildEvents(config);
        TaskWorkflow workflow = new TaskWorkflow(controls.claimer(),
                buildProcessor(config), controls.recorder(), events);
        return new WorkerService(config.workerId(), config.threads(), workflow, events,
                new AtomicSummaryWriter(config.sharedDir()));
    }

    private static EventPublisher buildEvents(WorkerConfig config) {
        var journal = new MutexJournal(
                new FileLockJournal(config.sharedDir().resolve(JOURNAL_FILE)));
        return new EventPublisher()
                .subscribe(new ConsoleEventLogger(System.out))
                .subscribe(new JournalEventListener(journal));
    }

    private static TaskProcessor buildProcessor(WorkerConfig config) {
        return new SimulatedLatencyProcessor(new TextAnalysisProcessor(),
                config.minWork(), config.maxWork());
    }
}
