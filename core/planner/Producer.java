package planner;

public class Producer extends Thread {
    private final Integer producerId;

    public Producer(Integer producerId) {
        this.producerId = producerId;
    }

    @Override
    public void run() {
        System.out.println("Current producer: " + this.producerId);
        try {
            long sleepInterval = (long) 2.0;
            Thread.sleep(sleepInterval);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
