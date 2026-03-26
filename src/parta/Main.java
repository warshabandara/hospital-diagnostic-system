package parta;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Hospital Diagnostics Coordination System\n");

        runWorkload1();
        Thread.sleep(2000);
        runWorkload2();
    }

    private static void runWorkload1() throws InterruptedException {
        System.out.println("\n--- Starting Workload 1: Calm Period (Reader-Heavy) ---");

        BoundedQueue queue = new BoundedQueue(50);
        SystemState state = new SystemState();
        Metrics metrics = new Metrics();
        metrics.start();

        List<Thread> threads = new ArrayList<>();
        List<Clinic> clinics = new ArrayList<>();
        List<Analyzer> analyzers = new ArrayList<>();
        List<Auditor> auditors = new ArrayList<>();
        List<Supervisor> supervisors = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
            Clinic clinic = new Clinic("Clinic-" + (i + 1), queue, 2, 15);
            clinics.add(clinic);
            Thread t = new Thread(clinic);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            Analyzer analyzer = new Analyzer(i + 1, queue, state, 200, 10000);
            analyzers.add(analyzer);
            Thread t = new Thread(analyzer);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 5; i++) {
            Auditor auditor = new Auditor(i + 1, state, queue, 100, 15);
            auditors.add(auditor);
            Thread t = new Thread(auditor);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 1; i++) {
            Supervisor supervisor = new Supervisor(i + 1, state, 2000, 15);
            supervisors.add(supervisor);
            Thread t = new Thread(supervisor);
            threads.add(t);
            t.start();
        }

        Thread monitor = new Thread(() -> {
            for (int i = 0; i < 150; i++) {
                metrics.recordQueueSize(queue.size());
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        monitor.start();

        Thread.sleep(15000);

        clinics.forEach(Clinic::stop);

        Thread.sleep(2000);

        analyzers.forEach(Analyzer::stop);
        auditors.forEach(Auditor::stop);
        supervisors.forEach(Supervisor::stop);

        for (Thread t : threads) {
            t.interrupt();
            t.join(1000);
        }
        monitor.interrupt();
        monitor.join(1000);

        metrics.end();

        int totalProcessed = analyzers.stream().mapToInt(Analyzer::getProcessed).sum();
        int totalExpired = analyzers.stream().mapToInt(Analyzer::getExpired).sum();
        int totalAdmitted = totalProcessed + totalExpired;

        metrics.setTotalAdmitted(totalAdmitted);
        metrics.setTotalProcessed(totalProcessed);
        metrics.setTotalExpired(totalExpired);
        metrics.setTotalRejected(queue.getRejected());
        metrics.print("Calm Period");

        int totalReads = auditors.stream().mapToInt(Auditor::getReadsPerformed).sum();
        int totalWrites = supervisors.stream().mapToInt(Supervisor::getWritesPerformed).sum();
        System.out.println("Total Auditor Reads: " + totalReads);
        System.out.println("Total Supervisor Writes: " + totalWrites);
    }

    private static void runWorkload2() throws InterruptedException {
        System.out.println("\n--- Starting Workload 2: Emergency Surge (Writer-Heavy) ---");

        BoundedQueue queue = new BoundedQueue(50);
        SystemState state = new SystemState();
        Metrics metrics = new Metrics();
        metrics.start();

        List<Thread> threads = new ArrayList<>();
        List<Clinic> clinics = new ArrayList<>();
        List<Analyzer> analyzers = new ArrayList<>();
        List<Auditor> auditors = new ArrayList<>();
        List<Supervisor> supervisors = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Clinic clinic = new Clinic("Clinic-" + (i + 1), queue, 10, 15);
            clinics.add(clinic);
            Thread t = new Thread(clinic);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            Analyzer analyzer = new Analyzer(i + 1, queue, state, 150, 5000);
            analyzers.add(analyzer);
            Thread t = new Thread(analyzer);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 2; i++) {
            Auditor auditor = new Auditor(i + 1, state, queue, 500, 15);
            auditors.add(auditor);
            Thread t = new Thread(auditor);
            threads.add(t);
            t.start();
        }

        for (int i = 0; i < 3; i++) {
            Supervisor supervisor = new Supervisor(i + 1, state, 800, 15);
            supervisors.add(supervisor);
            Thread t = new Thread(supervisor);
            threads.add(t);
            t.start();
        }

        Thread monitor = new Thread(() -> {
            for (int i = 0; i < 150; i++) {
                metrics.recordQueueSize(queue.size());
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        monitor.start();

        Thread.sleep(15000);

        clinics.forEach(Clinic::stop);

        Thread.sleep(2000);

        analyzers.forEach(Analyzer::stop);
        auditors.forEach(Auditor::stop);
        supervisors.forEach(Supervisor::stop);

        for (Thread t : threads) {
            t.interrupt();
            t.join(1000);
        }
        monitor.interrupt();
        monitor.join(1000);

        metrics.end();

        int totalProcessed = analyzers.stream().mapToInt(Analyzer::getProcessed).sum();
        int totalExpired = analyzers.stream().mapToInt(Analyzer::getExpired).sum();
        int totalAdmitted = totalProcessed + totalExpired;

        metrics.setTotalAdmitted(totalAdmitted);
        metrics.setTotalProcessed(totalProcessed);
        metrics.setTotalExpired(totalExpired);
        metrics.setTotalRejected(queue.getRejected());
        metrics.print("Emergency Surge");

        int totalReads = auditors.stream().mapToInt(Auditor::getReadsPerformed).sum();
        int totalWrites = supervisors.stream().mapToInt(Supervisor::getWritesPerformed).sum();
        System.out.println("Total Auditor Reads: " + totalReads);
        System.out.println("Total Supervisor Writes: " + totalWrites);
    }
}
