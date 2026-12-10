package edu.so.lab.infrastructure.persistence;

import edu.so.lab.application.port.out.ResultRecorder;
import edu.so.lab.application.port.out.TaskClaimer;

/** Familia segura: SKIP LOCKED para leer y advisory lock para el contador global. */
final class SafeConcurrencyFactory implements ConcurrencyControlFactory {

    private final TransactionTemplate transactions;

    SafeConcurrencyFactory(TransactionTemplate transactions) {
        this.transactions = transactions;
    }

    @Override
    public TaskClaimer claimer() {
        return new SkipLockedTaskClaimer(transactions);
    }

    @Override
    public ResultRecorder recorder() {
        return new JdbcResultRecorder(transactions,
                new AdvisoryLockedCounter(new ReadModifyWriteCounter()));
    }
}
