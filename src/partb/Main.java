package partb;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Running Demo 1: BlockingQueue Implementation...\n");
        DemoBlockingQueue.main(args);

        System.out.println("\n\n");
        Thread.sleep(2000);

        System.out.println("Running Demo 2: ReentrantLock + Condition Implementation...\n");
        DemoReentrantLock.main(args);
    }
}
