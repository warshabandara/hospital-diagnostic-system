package parta;

import java.util.LinkedList;
import java.util.Queue;

public class BoundedQueue {
    private final Queue<TestOrder> queue;
    private final int capacity;
    private int rejected = 0;

    public BoundedQueue(int capacity) {
        this.queue = new LinkedList<>();
        this.capacity = capacity;
    }

    public synchronized boolean offer(TestOrder order) {
        while (queue.size() >= capacity) {
            try {
                System.out.println("[QUEUE] Thread " + Thread.currentThread().getName() + " WAITING (queue full)");
                wait();
                System.out.println("[QUEUE] Thread " + Thread.currentThread().getName() + " WOKE UP");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        queue.offer(order);
        System.out.println("[QUEUE] Added " + order + " (size=" + queue.size() + ")");
        notifyAll();
        return true;
    }

    public synchronized boolean tryOffer(TestOrder order) {
        if (queue.size() >= capacity) {
            rejected++;
            System.out.println("[QUEUE] REJECTED " + order + " (queue full)");
            return false;
        }
        queue.offer(order);
        notify();
        return true;
    }

    public synchronized TestOrder take() {
        while (queue.isEmpty()) {
            try {
                System.out.println("[QUEUE] " + Thread.currentThread().getName() + " WAITING (queue empty)");
                wait();
                System.out.println("[QUEUE] " + Thread.currentThread().getName() + " WOKE UP");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        TestOrder order = queue.poll();
        System.out.println("[QUEUE] " + Thread.currentThread().getName() + " took " + order + " (size=" + queue.size() + ")");
        notifyAll();
        return order;
    }

    public synchronized int size() {
        return queue.size();
    }

    public synchronized int getRejected() {
        return rejected;
    }
}
