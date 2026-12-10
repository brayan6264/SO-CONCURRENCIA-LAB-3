package edu.so.lab.infrastructure.filesystem;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Decorador con mutex ENTRE HILOS del mismo contenedor. Es obligatorio porque los
 * FileLock pertenecen a la JVM completa: dos hilos pidiendo el mismo lock lanzarian
 * OverlappingFileLockException. Jerarquia: mutex local -> lock de archivo global.
 */
public final class MutexJournal implements Journal {

    private final ReentrantLock mutex = new ReentrantLock(true);
    private final Journal delegate;

    public MutexJournal(Journal delegate) {
        this.delegate = delegate;
    }

    @Override
    public void append(String line) {
        mutex.lock();
        try {
            delegate.append(line);
        } finally {
            mutex.unlock();
        }
    }
}
