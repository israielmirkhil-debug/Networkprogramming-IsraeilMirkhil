
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

class ClientTask implements Runnable {

    private final int clientId;

    private final AtomicInteger completedClients;
    private final Set<Integer> activeClients;

    public ClientTask(
            int clientId,
            AtomicInteger completedClients,
            Set<Integer> activeClients) {

        this.clientId = clientId;
        this.completedClients = completedClients;
        this.activeClients = activeClients;
    }

    @Override
    public void run() {

        String threadName = Thread.currentThread().getName();

        activeClients.add(clientId);

        System.out.println(
                "Client " + clientId
                + " | Thread: " + threadName
                + " | Status: STARTED"
        );

        try {

            // Simulate client task
            Thread.sleep(1000);

            System.out.println(
                    "Client " + clientId
                    + " | Thread: " + threadName
                    + " | Status: PROCESSING"
            );

            Thread.sleep(1000);

            System.out.println(
                    "Client " + clientId
                    + " | Thread: " + threadName
                    + " | Status: COMPLETED"
            );

            completedClients.incrementAndGet();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "Client " + clientId
                    + " | Thread: " + threadName
                    + " | Status: INTERRUPTED"
            );

        } finally {

            activeClients.remove(clientId);
        }
    }
}

public class MultiClientTaskSimulator {

    public static void main(String[] args) {

        int totalClients = 20;
        int poolSize = 4;

        AtomicInteger completedClients = new AtomicInteger(0);

        Set<Integer> activeClients =
                ConcurrentHashMap.newKeySet();

        ExecutorService executor =
                Executors.newFixedThreadPool(poolSize);

        System.out.println("==================================");
        System.out.println(" JAVA MULTI-CLIENT TASK SIMULATOR");
        System.out.println("==================================");

        System.out.println("Total Clients: " + totalClients);
        System.out.println("Thread Pool Size: " + poolSize);

        // Submit 20 client tasks
        for (int i = 1; i <= totalClients; i++) {

            ClientTask task = new ClientTask(
                    i,
                    completedClients,
                    activeClients
            );

            executor.submit(task);
        }

        // Orderly shutdown
        executor.shutdown();

        try {

            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {

                System.out.println("Tasks taking too long. Stopping...");

                executor.shutdownNow();

                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.out.println("Executor did not terminate.");
                }
            }

        } catch (InterruptedException e) {

            executor.shutdownNow();
            Thread.currentThread().interrupt();

            System.out.println("Main thread interrupted.");
        }

        System.out.println("\n==================================");
        System.out.println("       FINAL RESULTS");
        System.out.println("==================================");

        System.out.println(
                "Total Clients: " + totalClients
        );

        System.out.println(
                "Completed Clients: " + completedClients.get()
        );

        System.out.println(
                "Active Clients: " + activeClients
        );

        System.out.println("Executor Shutdown: " + executor.isTerminated());

        System.out.println("All tasks finished.");
    }
}
