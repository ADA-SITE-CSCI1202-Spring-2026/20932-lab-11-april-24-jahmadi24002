public class ProcessorScaling {

    static class CalculationTask implements Runnable {
        @Override
        public void run() {
            long totalSum = 0;
            for (int i = 0; i < 10_000_000; i++) {
                totalSum += (long) Math.pow(i, 3) + (i * i);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int logicalCoreCount = Runtime.getRuntime().availableProcessors();
        
        long singleThreadStartTime = System.currentTimeMillis();
        Thread singleWorker = new Thread(new CalculationTask());
        singleWorker.start();
        singleWorker.join();
        long singleThreadEndTime = System.currentTimeMillis();
        
        long multiThreadStartTime = System.currentTimeMillis();
        Thread[] workerPool = new Thread[logicalCoreCount];
        for (int i = 0; i < logicalCoreCount; i++) {
            workerPool[i] = new Thread(new CalculationTask());
            workerPool[i].start();
        }

        for (Thread worker : workerPool) {
            worker.join();
        }
        long multiThreadEndTime = System.currentTimeMillis();

        System.out.println("Cores: " + logicalCoreCount);
        System.out.println("Single-thread duration: " + (singleThreadEndTime - singleThreadStartTime) + "ms");
        System.out.println("Multi-thread duration: " + (multiThreadEndTime - multiThreadStartTime) + "ms");
    }
}