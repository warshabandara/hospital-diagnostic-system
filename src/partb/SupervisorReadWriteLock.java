package partb;

import java.util.Random;

public class SupervisorReadWriteLock implements Runnable {
    private final int id;
    private final SystemStateReadWriteLock state;
    private final int intervalMs;
    private final int durationSeconds;
    private volatile boolean running = true;
    private final Random random = new Random();
    private int writesPerformed = 0;

    public SupervisorReadWriteLock(int id, SystemStateReadWriteLock state, int intervalMs, int durationSeconds) {
        this.id = id;
        this.state = state;
        this.intervalMs = intervalMs;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void run() {
        System.out.println("[SUPERVISOR] Supervisor-" + id + " STARTED");
        long startTime = System.currentTimeMillis();
        long endTime = startTime + (durationSeconds * 1000L);

        while (running && System.currentTimeMillis() < endTime) {
            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            state.startWrite();
            try {
                int operation = random.nextInt(3);
                String action = "";
                switch (operation) {
                    case 0:
                        int newCapacity = 3 + random.nextInt(5);
                        state.setAnalyzerCapacity(newCapacity);
                        action = "Set capacity=" + newCapacity;
                        break;
                    case 1:
                        String newMode = random.nextBoolean() ? "FIFO" : "Priority";
                        state.setPriorityMode(newMode);
                        action = "Set mode=" + newMode;
                        break;
                    case 2:
                        boolean maintenance = random.nextBoolean();
                        state.setMaintenanceMode(maintenance);
                        action = "Set maintenance=" + maintenance;
                        break;
                }

                writesPerformed++;
                System.out.println("[SUPERVISOR] Supervisor-" + id + " updated config: " + action);

                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                state.endWrite();
                break;
            } finally {
                state.endWrite();
            }
        }
        System.out.println("[SUPERVISOR] Supervisor-" + id + " TERMINATED");
    }

    public void stop() {
        running = false;
    }

    public int getWritesPerformed() {
        return writesPerformed;
    }
}
