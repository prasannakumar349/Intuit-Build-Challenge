import java.util.LinkedList;

/**
 *  Class that demonstrates the producer-consumer pattern using a blocking queue.
 */
public class ProducerConsumerDemo {
    
    public static void main(String[] args) {
        System.out.println("BlockingQueue Implementation (Custom with wait/notify)");
        System.out.println();
        
        // Source container: LinkedList with initial items
        LinkedList<String> source = new LinkedList<>();
        for (int i = 1; i <= 10; i++) {
            source.add("Item-" + i);
        }
        
        // Destination: Empty container
        LinkedList<String> destination = new LinkedList<>();
        
        // Blocking queue with a capacity of 3
        BlockingQueue<String> sharedQueue = new BlockingQueue<>(3);
        
        int sourceSize = source.size();
        
        System.out.println("Starting both the producer and consumer threads...");
        System.out.println();
        
        // Create producer and consumer threads
        Producer<String> producer = new Producer<>("BlockingQueue-Producer", source, sharedQueue, 100);
        Consumer<String> consumer = new Consumer<>("BlockingQueue-Consumer", sharedQueue, destination, 150);
        
        // Create producer and consumer threads
        Thread producerThread = new Thread(producer, "BlockingQueue-Producer");
        Thread consumerThread = new Thread(consumer, "BlockingQueue-Consumer");
        
        // Start producer and consumer threads
        System.out.println("BlockingQueue-Producer started");
        System.out.println("BlockingQueue-Consumer started");
        System.out.println();
        
        producerThread.start();
        consumerThread.start();
        
        // Wait for producer and consumer threads to complete
        try {
            producerThread.join();
            consumerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted!");
        }
        
        // Print the results of the producer-consumer pattern
        System.out.println();
        System.out.println("=== Results with BlockingQueue Implementation ===");
        System.out.println();
        System.out.println("The size of the source container: " + source.size());
        System.out.println("The size of the destination container: " + destination.size());
        System.out.println("The size of the BlockingQueue: " + sharedQueue.size());
        System.out.println();
        
        // Check if all items were successfully transferred from the source container to the destination container
        if (sourceSize == destination.size() && sourceSize == consumer.getItemsConsumed()) {
            System.out.println("✓ Success: All items were successfully transferred!");
        } else {
            System.out.println("✗ Warning: Item count mismatch!");
        }
        System.out.println();
    }
    
}
