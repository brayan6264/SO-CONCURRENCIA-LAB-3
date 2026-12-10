package edu.so.lab.infrastructure.filesystem;

import edu.so.lab.application.port.out.SummaryWriter;
import edu.so.lab.application.service.WorkerReport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Escritura atomica: se escribe en un temporal del mismo directorio y se renombra
 * con ATOMIC_MOVE (rename(2)); ningun lector ve jamas un archivo a medio escribir.
 */
public final class AtomicSummaryWriter implements SummaryWriter {

    private final Path directory;

    public AtomicSummaryWriter(Path directory) {
        this.directory = directory;
    }

    @Override
    public void write(WorkerReport report) {
        Path target = directory.resolve("summary-" + report.workerId() + ".txt");
        try {
            Path temp = Files.createTempFile(directory, report.workerId(), ".tmp");
            Files.writeString(temp, render(report), StandardCharsets.UTF_8);
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo publicar " + target, e);
        }
    }

    private static String render(WorkerReport report) {
        return "worker=%s%nprocessed=%d%nfailed=%d%nelapsed_ms=%d%n".formatted(
                report.workerId(), report.processed(), report.failed(),
                report.elapsed().toMillis());
    }
}
