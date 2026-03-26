package partb;

import java.util.ArrayList;
import java.util.List;

public class PerformanceComparison {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Performance Comparison: Part A vs Part B\n");

        System.out.println("Running identical workload on all implementations...\n");

        testBlockingQueue();
        Thread.sleep(2000);

        testReentrantLock();
        Thread.sleep(2000);

        System.out.println("Comparison Complete");
    }

    private static void testBlockingQueue() throws InterruptedException {
        System.out.println("=== Implementation 1: BlockingQueue ===\n");

        BoundedQueueBlockingQueue queue = new BoundedQueueBlockingQueue(50);
        SystemStateReadWriteLock state = new SystemStateReadWriteLock();
        Metrics metrics = new Metrics();

        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        metrics.start();

        List<Thread> threads = new ArrayList<>();
        List<ClinicBlockingQueue> clinics = new ArrayList<>();
        List<AnalyzerBlockingQueue> analyzers = new ArrayList<>();
        List<AuditorReadWriteLock> auditors = new ArrayList<>();
        List<SupervisorReadWriteLock> supervisors = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            ClinicBlockingQueue clinic = new ClinicBlockingQueue("Clinic-" + (i + 1), queue, 5, 10);
            clinics.add(clinic);
            Thread t = new Thread(clinic);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            AnalyzerBlockingQueue analyzer = new AnalyzerBlockingQueue(i + 1, queue, state, 200, 10000);
            analyzers.add(analyzer);
            Thread t = new Thread(analyzer);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            AuditorReadWriteLock auditor = new AuditorReadWriteLock(i + 1, state, queue, 300, 10);
            auditors.add(auditor);
            Thread t = new Thread(auditor);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 2; i++) {
            SupervisorReadWriteLock supervisor = new SupervisorReadWriteLock(i + 1, state, 1500, 10);
            supervisors.add(supervisor);
            Thread t = new Thread(supervisor);
            threads.add(t);
            t.start();
        }

        Thread monitor = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                metrics.recordQueueSize(queue.size());
                try { Thread.sleep(100); } catch (InterruptedException e) { break; }
            }
        });
        monitor.start();

        Thread.sleep(10000);
        clinics.forEach(ClinicBlockingQueue::stop);
        Thread.sleep(2000);

        analyzers.forEach(AnalyzerBlockingQueue::stop);
        auditors.forEach(AuditorReadWriteLock::stop);
        supervisors.forEach(SupervisorReadWriteLock::stop);

        for (Thread t : threads) {
            t.interrupt();
            t.join(1000);
        }
        monitor.interrupt();
        monitor.join(1000);

        metrics.end();
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        int totalProcessed = analyzers.stream().mapToInt(AnalyzerBlockingQueue::getProcessed).sum();
        int totalExpired = analyzers.stream().mapToInt(AnalyzerBlockingQueue::getExpired).sum();
        int totalAdmitted = totalProcessed + totalExpired;

        metrics.setTotalAdmitted(totalAdmitted);
        metrics.setTotalProcessed(totalProcessed);
        metrics.setTotalExpired(totalExpired);
        metrics.setTotalRejected(queue.getRejected());
        metrics.print("BlockingQueue");

        int totalReads = auditors.stream().mapToInt(AuditorReadWriteLock::getReadsPerformed).sum();
        int totalWrites = supervisors.stream().mapToInt(SupervisorReadWriteLock::getWritesPerformed).sum();
        System.out.println("Total Auditor Reads: " + totalReads);
        System.out.println("Total Supervisor Writes: " + totalWrites);
        System.out.println("Memory Delta: " + (endMemory - startMemory) / 1024 + " KB");
    }

    private static void testReentrantLock() throws InterruptedException {
        System.out.println("\n=== Implementation 2: ReentrantLock + Condition ===\n");

        BoundedQueueReentrantLock queue = new BoundedQueueReentrantLock(50);
        SystemStateReadWriteLock state = new SystemStateReadWriteLock();
        Metrics metrics = new Metrics();

        long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        metrics.start();

        List<Thread> threads = new ArrayList<>();
        List<ClinicReentrantLock> clinics = new ArrayList<>();
        List<AnalyzerReentrantLock> analyzers = new ArrayList<>();
        List<AuditorReadWriteLock> auditors = new ArrayList<>();
        List<SupervisorReadWriteLock> supervisors = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            ClinicReentrantLock clinic = new ClinicReentrantLock("Clinic-" + (i + 1), queue, 5, 10);
            clinics.add(clinic);
            Thread t = new Thread(clinic);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            AnalyzerReentrantLock analyzer = new AnalyzerReentrantLock(i + 1, queue, state, 200, 10000);
            analyzers.add(analyzer);
            Thread t = new Thread(analyzer);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            AuditorReadWriteLock auditor = new AuditorReadWriteLock(i + 1, state, queue, 300, 10);
            auditors.add(auditor);
            Thread t = new Thread(auditor);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 2; i++) {
            SupervisorReadWriteLock supervisor = new SupervisorReadWriteLock(i + 1, state, 1500, 10);
            supervisors.add(supervisor);
            Thread t = new Thread(supervisor);
            threads.add(t);
            t.start();
        }

        Thread monitor = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                metrics.recordQueueSize(queue.size());
                try { Thread.sleep(100); } catch (InterruptedException e) { break; }
            }
        });
        monitor.start();

        Thread.sleep(10000);
        clinics.forEach(ClinicReentrantLock::stop);
        Thread.sleep(2000);

        analyzers.forEach(AnalyzerReentrantLock::stop);
        auditors.forEach(AuditorReadWriteLock::stop);
        supervisors.forEach(SupervisorReadWriteLock::stop);

        for (Thread t : threads) {
            t.interrupt();
            t.join(1000);
        }
        monitor.interrupt();
        monitor.join(1000);

        metrics.end();
        long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        int totalProcessed = analyzers.stream().mapToInt(AnalyzerReentrantLock::getProcessed).sum();
        int totalExpired = analyzers.stream().mapToInt(AnalyzerReentrantLock::getExpired).sum();
        int totalAdmitted = totalProcessed + totalExpired;

        metrics.setTotalAdmitted(totalAdmitted);
        metrics.setTotalProcessed(totalProcessed);
        metrics.setTotalExpired(totalExpired);
        metrics.setTotalRejected(queue.getRejected());
        metrics.print("ReentrantLock + Condition");

        int totalReads = auditors.stream().mapToInt(AuditorReadWriteLock::getReadsPerformed).sum();
        int totalWrites = supervisors.stream().mapToInt(SupervisorReadWriteLock::getWritesPerformed).sum();
        System.out.println("Total Auditor Reads: " + totalReads);
        System.out.println("Total Supervisor Writes: " + totalWrites);
        System.out.println("Memory Difference: " + (endMemory - startMemory) / 1024 + " KB");
    }
}
