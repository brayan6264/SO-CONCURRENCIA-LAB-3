package edu.so.lab.infrastructure.bootstrap;

import edu.so.lab.application.service.WorkerReport;
import edu.so.lab.infrastructure.config.WorkerConfig;

/** Adaptador de entrada (driving): arranca el worker desde la linea de comandos. */
public final class WorkerMain {

    private WorkerMain() {
    }

    public static void main(String[] args) {
        WorkerConfig config = WorkerConfig.builder().from(System.getenv()).build();
        System.out.printf("Iniciando %s en modo %s con %d hilos y %d conexiones%n",
                config.workerId(), config.mode(), config.threads(), config.maxConnections());
        WorkerReport report = WorkerAssembler.assemble(config).run();
        System.exit(report.failed() == 0 ? 0 : 1);
    }
}
