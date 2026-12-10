package edu.so.lab.infrastructure.filesystem;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Exclusion mutua ENTRE CONTENEDORES sobre el archivo compartido: FileChannel.lock()
 * pide un lock exclusivo al kernel (fcntl/flock en Linux). Todos los contenedores
 * comparten el kernel del host, asi que el lock es efectivo entre procesos.
 */
public final class FileLockJournal implements Journal {

    private final Path file;

    public FileLockJournal(Path file) {
        this.file = file;
    }

    @Override
    public void append(String line) {
        ByteBuffer bytes = ByteBuffer.wrap((line + System.lineSeparator())
                .getBytes(StandardCharsets.UTF_8));
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE,
                StandardOpenOption.WRITE, StandardOpenOption.APPEND);
             FileLock ignored = channel.lock()) {
            writeFully(channel, bytes);
            channel.force(false);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir en " + file, e);
        }
    }

    private static void writeFully(FileChannel channel, ByteBuffer bytes) throws IOException {
        while (bytes.hasRemaining()) {
            channel.write(bytes);
        }
    }
}
