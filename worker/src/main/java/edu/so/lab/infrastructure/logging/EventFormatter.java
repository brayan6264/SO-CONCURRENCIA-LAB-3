package edu.so.lab.infrastructure.logging;

import edu.so.lab.domain.model.WorkerEvent;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/** Formato unico de linea de log con timestamp en microsegundos (UTC). */
public final class EventFormatter {

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS").withZone(ZoneOffset.UTC);

    private EventFormatter() {
    }

    public static String format(WorkerEvent event) {
        return "%s | %-9s | %-12s | %-15s | task=%-4d | %s".formatted(
                TIMESTAMP.format(event.at()), event.type(), event.workerId(),
                event.thread(), event.taskId(), event.detail());
    }
}
