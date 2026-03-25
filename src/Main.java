import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main{
    public static void main(String[] args) throws IOException , InterruptedException {

        Broker broker = new Broker();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0 ; i < 1 ; i++){
            Thread t = new Thread(new Producer(broker , i+1));
            threads.add(t);
        }

        for (int i = 0 ; i < 1 ; i++){
            Thread t = new Thread(new Consumer(broker , i+1));
            threads.add(t);
        }

        long stTime = System.nanoTime();
        long startMemoryBytes = getUsedMemoryBytes();

        for (Thread t : threads){
            t.start();
        }

        for (Thread t :  threads){
            t.join();
        }

        long endTime = System.nanoTime();
        long endMemoryBytes = getUsedMemoryBytes();

        double totTime =  (endTime - stTime)/1_000_000_000.0;

        System.out.println("Total time in seconds " + totTime);
        System.out.println("Memory used at start " + bytesToMb(startMemoryBytes) + " MB");
        System.out.println("Memory used at end " + bytesToMb(endMemoryBytes) + " MB");
        System.out.println("Net memory used " + bytesToMb(endMemoryBytes - startMemoryBytes) + " MB");

    }

    private static long getUsedMemoryBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private static double bytesToMb(long bytes) {
        return bytes / (1024.0 * 1024.0);
    }
}

