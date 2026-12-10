package edu.so.lab.infrastructure;

import edu.so.lab.infrastructure.filesystem.FileLockJournal;
import edu.so.lab.infrastructure.filesystem.Journal;
import edu.so.lab.infrastructure.filesystem.MutexJournal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Muchos hilos escriben a la vez: ninguna linea se pierde ni se corrompe. */
class FileJournalConcurrencyTest {

    private static final int LINES = 400;

    @Test
    void concurrentAppendsKeepEveryLineIntact(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("journal.log");
        Journal journal = new MutexJournal(new FileLockJournal(file));

        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, LINES).forEach(i ->
                    pool.submit(() -> journal.append("linea-%04d-fin".formatted(i))));
        }

        List<String> lines = Files.readAllLines(file);
        assertEquals(LINES, lines.size());
        assertTrue(lines.stream().allMatch(l -> l.matches("linea-\\d{4}-fin")));
    }
}
