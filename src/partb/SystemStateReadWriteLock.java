package partb;

import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.atomic.AtomicLong;

public class SystemStateReadWriteLock {
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private int analyzerCapacity = 5;
    private String priorityMode = "FIFO";
    private boolean maintenanceMode = false;

    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalExpired = new AtomicLong(0);

    public void startRead() {
        rwLock.readLock().lock();
        System.out.println("[RWL] " + Thread.currentThread().getName() + " START READ");
    }

    public void endRead() {
        System.out.println("[RWL] " + Thread.currentThread().getName() + " END READ");
        rwLock.readLock().unlock();
    }

    public void startWrite() {
        System.out.println("[RWL] " + Thread.currentThread().getName() + " WAITING TO WRITE");
        rwLock.writeLock().lock();
        System.out.println("[RWL] " + Thread.currentThread().getName() + " START WRITE");
    }

    public void endWrite() {
        System.out.println("[RWL] " + Thread.currentThread().getName() + " END WRITE");
        rwLock.writeLock().unlock();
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

    public void incrementProcessed() {
        totalProcessed.incrementAndGet();
    }

    public void incrementExpired() {
        totalExpired.incrementAndGet();
    }

    public long getTotalProcessed() {
        return totalProcessed.get();
    }

    public long getTotalExpired() {
        return totalExpired.get();
    }
}
