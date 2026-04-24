class DataBuffer {
    private int sharedData;
    private boolean isDataAvailable = false;

    public synchronized int consume() {
        while (!isDataAvailable) {
            try {
                wait();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }
        
        isDataAvailable = false;
        notify();
        return sharedData;
    }

    public synchronized void produce(int newData) {
        while (isDataAvailable) {
            try {
                wait();
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }
        
        this.sharedData = newData;
        isDataAvailable = true;
        notify();
    }
}

public class ThreadCoordination {
    public static void main(String[] args) {
        DataBuffer buffer = new DataBuffer();

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                buffer.produce(i);
                System.out.println("Sent: " + i);
            }
        });

        Thread consumer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                int receivedValue = buffer.consume();
                System.out.println("Received: " + receivedValue);
            }
        });

        producer.start();
        consumer.start();
    }
}