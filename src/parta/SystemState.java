package parta;

public class SystemState {
    private int activeReaders = 0;
    private int activeWriters = 0;
    private int waitingWriters = 0;

    private int analyzerCapacity = 5;
    private String priorityMode = "FIFO";
    private boolean maintenanceMode = false;

    private long totalProcessed = 0;
    private long totalExpired = 0;

    public synchronized void startRead() {
        while (activeWriters > 0 || waitingWriters > 0) {
            try {
                System.out.println("[RW] " + Thread.currentThread().getName() + " BLOCKED (writers active/waiting)");
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        activeReaders++;
        System.out.println("[RW] " + Thread.currentThread().getName() + " START READ (readers=" + activeReaders + ")");
    }

    public synchronized void endRead() {
        activeReaders--;
        System.out.println("[RW] " + Thread.currentThread().getName() + " END READ (readers=" + activeReaders + ")");
        if (activeReaders == 0) {
            notifyAll();
        }
    }

    public synchronized void startWrite() {
        waitingWriters++;
        System.out.println("[RW] " + Thread.currentThread().getName() + " WAITING TO WRITE (waiting=" + waitingWriters + ")");
        while (activeReaders > 0 || activeWriters > 0) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                waitingWriters--;
                return;
            }
        }
        waitingWriters--;
        activeWriters++;
        System.out.println("[RW] " + Thread.currentThread().getName() + " START WRITE");
    }

    public synchronized void endWrite() {
        activeWriters--;
        System.out.println("[RW] " + Thread.currentThread().getName() + " END WRITE");
        notifyAll();
    }

    public int getAnalyzerCapacity() {
        return analyzerCapacity;
    }

    public void setAnalyzerCapacity(int capacity) {
        this.analyzerCapacity = capacity;
    }

    public String getPriorityMode() {
        return priorityMode;
    }

    public void setPriorityMode(String mode) {
        this.priorityMode = mode;
    }

    public boolean isMaintenanceMode() {
        return maintenanceMode;
    }

    public void setMaintenanceMode(boolean mode) {
        this.maintenanceMode = mode;
    }

    public synchronized void incrementProcessed() {
        totalProcessed++;
    }

    public synchronized void incrementExpired() {
        totalExpired++;
    }

    public long getTotalProcessed() {
        return totalProcessed;
    }

    public long getTotalExpired() {
        return totalExpired;
    }
}
