package partb;

import java.util.ArrayList;
import java.util.List;

public class QuickTest {
    public static void main(String[] args) throws InterruptedException {
        testBlockingQueue();
        System.out.println("\n" + "=".repeat(60) + "\n");
        testReentrantLock();
    }

    private static void testBlockingQueue() throws InterruptedException {
        System.out.println("Test 1: BlockingQueue Implementation");
        System.out.println("-".repeat(60));

        BoundedQueueBlockingQueue queue = new BoundedQueueBlockingQueue(10);
        SystemStateReadWriteLock state = new SystemStateReadWriteLock();

        List<Thread> threads = new ArrayList<>();

        ClinicBlockingQueue clinic = new ClinicBlockingQueue("Clinic-1", queue, 3, 3);
        Thread clinicThread = new Thread(clinic);
        threads.add(clinicThread);
        clinicThread.start();

        AnalyzerBlockingQueue analyzer = new AnalyzerBlockingQueue(1, queue, state, 200, 10000);
        Thread analyzerThread = new Thread(analyzer);
        threads.add(analyzerThread);
        analyzerThread.start();

        AuditorReadWriteLock auditor = new AuditorReadWriteLock(1, state, queue, 500, 3);
        Thread auditorThread = new Thread(auditor);
        threads.add(auditorThread);
        auditorThread.start();

        SupervisorReadWriteLock supervisor = new SupervisorReadWriteLock(1, state, 1500, 3);
        Thread supervisorThread = new Thread(supervisor);
        threads.add(supervisorThread);
        supervisorThread.start();

        Thread.sleep(3500);

        clinic.stop();
        analyzer.stop();
        auditor.stop();
        supervisor.stop();

        for (Thread t : threads) {
            t.interrupt();
            t.join(500);
        }

        System.out.println("\nBlockingQueue Test: Processed=" + analyzer.getProcessed());
    }

    private static void testReentrantLock() throws InterruptedException {
        System.out.println("Test 2: ReentrantLock + Condition Implementation");
        System.out.println("-".repeat(60));

        BoundedQueueReentrantLock queue = new BoundedQueueReentrantLock(10);
        SystemStateReadWriteLock state = new SystemStateReadWriteLock();

        List<Thread> threads = new ArrayList<>();

        ClinicReentrantLock clinic = new ClinicReentrantLock("Clinic-1", queue, 3, 3);
        Thread clinicThread = new Thread(clinic);
        threads.add(clinicThread);
        clinicThread.start();

        AnalyzerReentrantLock analyzer = new AnalyzerReentrantLock(1, queue, state, 200, 10000);
        Thread analyzerThread = new Thread(analyzer);
        threads.add(analyzerThread);
        analyzerThread.start();

        AuditorReadWriteLock auditor = new AuditorReadWriteLock(1, state, queue, 500, 3);
        Thread auditorThread = new Thread(auditor);
        threads.add(auditorThread);
        auditorThread.start();

        SupervisorReadWriteLock supervisor = new SupervisorReadWriteLock(1, state, 1500, 3);
        Thread supervisorThread = new Thread(supervisor);
        threads.add(supervisorThread);
        supervisorThread.start();

        Thread.sleep(3500);

        clinic.stop();
        analyzer.stop();
        auditor.stop();
        supervisor.stop();

        for (Thread t : threads) {
            t.interrupt();
            t.join(500);
        }

        System.out.println("\nReentrantLock Test: Processed=" + analyzer.getProcessed());
    }
}
