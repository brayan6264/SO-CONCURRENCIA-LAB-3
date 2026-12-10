package edu.so.lab.infrastructure.filesystem;

import edu.so.lab.application.port.out.WorkerEventListener;
import edu.so.lab.domain.model.WorkerEvent;
import edu.so.lab.infrastructure.logging.EventFormatter;

/** Observer que deja cada evento en la bitacora compartida. */
public final class JournalEventListener implements WorkerEventListener {

    private final Journal journal;

    public JournalEventListener(Journal journal) {
        this.journal = journal;
    }

    @Override
    public void onEvent(WorkerEvent event) {
        journal.append(EventFormatter.format(event));
    }
}
