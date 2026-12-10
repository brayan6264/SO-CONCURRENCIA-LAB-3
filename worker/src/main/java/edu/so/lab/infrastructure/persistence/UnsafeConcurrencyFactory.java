package edu.so.lab.infrastructure.persistence;

import edu.so.lab.application.port.out.ResultRecorder;
import edu.so.lab.application.port.out.TaskClaimer;

import java.time.Duration;

/** Familia insegura: sin locks, para reproducir duplicados y actualizaciones perdidas. */
final class UnsafeConcurrencyFactory implements ConcurrencyControlFactory {

    private static final Duration RACE_WINDOW = Duration.ofMillis(30);

    private final TransactionTemplate transactions;

    UnsafeConcurrencyFactory(TransactionTemplate transactions) {
        this.transactions = transactions;
    }

    @Override
    public TaskClaimer claimer() {
        return new UnsafeTaskClaimer(transactions, RACE_WINDOW);
    }

    @Override
    public ResultRecorder recorder() {
        return new JdbcResultRecorder(transactions, new ReadModifyWriteCounter());
    }
}
