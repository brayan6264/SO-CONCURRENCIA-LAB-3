package edu.so.lab.domain;

import edu.so.lab.domain.model.ProcessedResult;
import edu.so.lab.domain.model.Task;
import edu.so.lab.domain.service.TextAnalysisProcessor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextAnalysisProcessorTest {

    private final TextAnalysisProcessor processor = new TextAnalysisProcessor();

    @Test
    void countsWordsAndKeepsTraceability() {
        ProcessedResult result = processor.process(new Task(7, "uno dos  tres"), "worker-1");

        assertEquals(7, result.taskId());
        assertEquals("worker-1", result.workerId());
        assertTrue(result.content().startsWith("words=3 chars=13 sha256="));
    }

    @Test
    void isDeterministicForTheSameInput() {
        Task task = new Task(1, "dato");

        assertEquals(processor.process(task, "a").content(),
                processor.process(task, "b").content());
    }
}
