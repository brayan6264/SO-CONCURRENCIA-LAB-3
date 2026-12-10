package edu.so.lab.infrastructure.persistence;

import java.time.Duration;

/** Pausa que respeta la interrupcion del hilo. */
final class Pause {

    private Pause() {
    }

    static void of(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
