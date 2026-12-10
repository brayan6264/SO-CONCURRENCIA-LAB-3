package edu.so.lab.application.service;

import java.time.Duration;

/** Resumen inmutable de la ejecucion de un worker. */
public record WorkerReport(String workerId, int processed, int failed, Duration elapsed) {
}
