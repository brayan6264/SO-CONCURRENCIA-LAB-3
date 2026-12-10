package edu.so.lab.infrastructure.persistence;

import edu.so.lab.application.port.out.ResultRecorder;
import edu.so.lab.application.port.out.TaskClaimer;

/** Abstract Factory: crea familias coherentes de adaptadores segun el modo de control. */
public interface ConcurrencyControlFactory {

    TaskClaimer claimer();

    ResultRecorder recorder();

    static ConcurrencyControlFactory forMode(ConcurrencyMode mode, TransactionTemplate tx) {
        return switch (mode) {
            case SAFE -> new SafeConcurrencyFactory(tx);
            case UNSAFE -> new UnsafeConcurrencyFactory(tx);
        };
    }
}
