package parta;

import java.util.ArrayList;
import java.util.List;

public class TestLogging {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Testing Logging - Short Demo ===\n");

        BoundedQueue queue = new BoundedQueue(10);
        SystemState state = new SystemState();

        List<Thread> threads = new ArrayList<>();

        Clinic clinic1 = new Clinic("Clinic-1", queue, 3, 5);
        Thread clinicThread = new Thread(clinic1, "Clinic-1");
        threads.add(clinicThread);
        clinicThread.start();

        for (int i = 0; i < 2; i++) {
            Analyzer analyzer = new Analyzer(i + 1, queue, state, 300, 10000);
            Thread t = new Thread(analyzer, "Analyzer-" + (i + 1));
            threads.add(t);
            t.start();
        }

        Auditor auditor = new Auditor(1, state, queue, 500, 5);
        Thread auditorThread = new Thread(auditor, "Auditor-1");
        threads.add(auditorThread);
        auditorThread.start();

        Supervisor supervisor = new Supervisor(1, state, 1500, 5);
        Thread supervisorThread = new Thread(supervisor, "Supervisor-1");
        threads.add(supervisorThread);
        supervisorThread.start();

        Thread.sleep(5000);

        clinic1.stop();

        Thread.sleep(1000);

        for (Thread t : threads) {
            t.interrupt();
            t.join(1000);
        }

        System.out.println("\n=== Demo Complete ===");
    }
}
