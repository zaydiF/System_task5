import java.util.concurrent.atomic.AtomicInteger;

class InterferenceExample {
    private final AtomicInteger counter = new AtomicInteger();
    private int sharedCounter = 0; // variable with synchronized

    public boolean stop() {
        return counter.incrementAndGet() > HUNDRED_MILLION;
    }

    // Synchronized increment method
    public synchronized void incrementCounter() {
        sharedCounter++;
    }

    // Synchronized getter
    public synchronized int getCounter() {
        return sharedCounter;
    }

    public void example() throws InterruptedException {
        InterferenceThread thread1 = new InterferenceThread(this);
        InterferenceThread thread2 = new InterferenceThread(this);
        thread1.start();
        thread2.start();
        thread1.join();
        thread2.join();
        System.out.println("Expected: " + (2 * HUNDRED_MILLION));
        System.out.println("Result: " + thread1.getI());
    }

    private static final int HUNDRED_MILLION = 100000000;
}

class InterferenceThread extends Thread {
    private final InterferenceExample checker;

    public InterferenceThread(InterferenceExample checker) {
        this.checker = checker;
    }

    private void increment() {
        checker.incrementCounter();
    }

    public int getI() {
        return checker.getCounter();
    }

    @Override
    public void run() {
        while (!checker.stop()) {
            increment();
        }
    }
}

/*
Example usage
*/

class Main {
    public static void main(String[] args) {
        InterferenceExample example = new InterferenceExample();
        try {
            example.example();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Thread was interrupted: " + e.getMessage());
        }
    }
}