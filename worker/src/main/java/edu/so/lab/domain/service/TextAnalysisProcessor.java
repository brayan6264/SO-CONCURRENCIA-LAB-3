package edu.so.lab.domain.service;

import edu.so.lab.domain.model.ProcessedResult;
import edu.so.lab.domain.model.Task;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Procesamiento puro e independiente: cuenta palabras y calcula un hash SHA-256. */
public final class TextAnalysisProcessor implements TaskProcessor {

    private static final int DIGEST_PREFIX = 12;

    @Override
    public ProcessedResult process(Task task, String workerId) {
        String text = task.description();
        String content = "words=%d chars=%d sha256=%s".formatted(
                countWords(text), text.length(), shortDigest(text));
        return new ProcessedResult(task.id(), workerId, content);
    }

    private static int countWords(String text) {
        String trimmed = text.strip();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }

    private static String shortDigest(String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).substring(0, DIGEST_PREFIX);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
