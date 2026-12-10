package edu.so.lab.domain.service;

import edu.so.lab.domain.model.ProcessedResult;
import edu.so.lab.domain.model.Task;

/** Estrategia de procesamiento de un lote (patron Strategy, decorable). */
@FunctionalInterface
public interface TaskProcessor {

    ProcessedResult process(Task task, String workerId);
}
