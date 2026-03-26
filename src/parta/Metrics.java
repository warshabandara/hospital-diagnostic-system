package parta;

public class Metrics {
    private long startTime;
    private long endTime;
    private int totalAdmitted;
    private int totalProcessed;
    private int totalExpired;
    private int totalRejected;
    private double avgQueueSize;
    private int peakQueueSize;
    private int queueSamples;

    public void start() {
        startTime = System.currentTimeMillis();
    }

    public void end() {
        endTime = System.currentTimeMillis();
    }

    public void recordQueueSize(int size) {
        avgQueueSize = (avgQueueSize * queueSamples + size) / (queueSamples + 1);
        queueSamples++;
        if (size > peakQueueSize) {
            peakQueueSize = size;
        }
    }

    public void setTotalAdmitted(int count) {
        this.totalAdmitted = count;
    }

    public void setTotalProcessed(int count) {
        this.totalProcessed = count;
    }

    public void setTotalExpired(int count) {
        this.totalExpired = count;
    }

    public void setTotalRejected(int count) {
        this.totalRejected = count;
    }

    public void print(String workloadName) {
        long durationMs = endTime - startTime;
        double durationSec = durationMs / 1000.0;

        System.out.println("\n=== Workload: " + workloadName + " ===");
        System.out.println("Duration: " + String.format("%.2f", durationSec) + "s");
        System.out.println("Throughput: " + String.format("%.2f", totalProcessed / durationSec) + " orders/sec");
        System.out.println("Total Admitted: " + totalAdmitted);
        System.out.println("Total Processed: " + totalProcessed);
        System.out.println("Total Expired: " + totalExpired);
        System.out.println("Total Rejected: " + totalRejected);
        System.out.println("Avg Queue Size: " + String.format("%.2f", avgQueueSize));
        System.out.println("Peak Queue Size: " + peakQueueSize);
        System.out.println("Success Rate: " + String.format("%.2f%%", 100.0 * totalProcessed / (totalAdmitted + totalRejected)));
    }
}
