import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This class contains unit tests for the Consumer class.
 * The tests are designed to cover the basic functionality of the Consumer class. 
 */
public class ConsumerTest {

    private BlockingQueue<String> queue;
    private LinkedList<String> destination;

    @BeforeEach
    public void setUp() {
        queue = new BlockingQueue<>(25);
        destination = new LinkedList<>();
    }

    // Basic construction and single-threaded behavior

    @Test
    @DisplayName("Constructor with default delay creates consumer with initial state")
    public void testConstructorWithDefaultDelay() {
        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination);
        assertNotNull(consumer);
        assertEquals("TestConsumer", consumer.getName());
        assertEquals(0, consumer.getItemsConsumed());
    }

    @Test
    @DisplayName("GetName returns correct name")
    public void testGetName() {
        Consumer<String> consumer = new Consumer<>("MyConsumer", queue, destination);
        assertEquals("MyConsumer", consumer.getName());
    }

   // Normal consumption: takes items, stops when queue returns null

    @Test
    @DisplayName("Consumer consumes multiple items and maintains FIFO order")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testConsumeMultipleItems() throws InterruptedException {
        queue.put("Item1");
        queue.put("Item2");
        queue.put("Item3");
        queue.setProducerDone();

        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination, 0);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join();

        assertEquals(3, consumer.getItemsConsumed());
        assertEquals(3, destination.size());
        assertEquals("Item1", destination.get(0));
        assertEquals("Item2", destination.get(1));
        assertEquals("Item3", destination.get(2));
        assertTrue(queue.isEmpty());
    }

    @Test
    @DisplayName("Consumer stops immediately when queue is empty and producer done")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testConsumerStopsImmediatelyWhenProducerDoneAndEmpty() throws InterruptedException {
        queue.setProducerDone();

        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination, 0);
        Thread thread = new Thread(consumer);

        long startTime = System.currentTimeMillis();
        thread.start();
        thread.join();
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        assertTrue(duration < 500, "Consumer should stop quickly when producer is done and queue is empty");
        assertEquals(0, consumer.getItemsConsumed());
        assertTrue(destination.isEmpty());
    }

    // Consumer blocks when queue is empty and resumes when item is added

    @Test
    @DisplayName("Consumer blocks when queue is empty and resumes when item is added")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testConsumerBlocksWhenQueueEmpty() throws InterruptedException {
        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination, 0);
        Thread thread = new Thread(consumer);
        thread.start();

        // Give consumer a chance to start and block on the take method
        Thread.sleep(100);
        assertEquals(0, consumer.getItemsConsumed());

        // Add one item and set the producer as done
        queue.put("Item1");
        queue.setProducerDone();

        thread.join();
        assertEquals(1, consumer.getItemsConsumed());
        assertEquals(1, destination.size());
        assertEquals("Item1", destination.get(0));
    }

    // Consumer handles interruption while blocked on empty queue

    @Test
    @DisplayName("Consumer handles interruption while blocked on empty queue")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testInterruptWhileBlockedOnEmptyQueue() throws InterruptedException {
        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination, 0);
        Thread thread = new Thread(consumer);
        thread.start();

        // Give consumer a chance to start and block on the take method
        Thread.sleep(100);
        thread.interrupt();
        thread.join();

        // No items were ever added to the blocking queue, so nothing should be consumed
        assertEquals(0, consumer.getItemsConsumed());
        assertTrue(destination.isEmpty());
    }

    // GetItemsConsumed reflects number of consumed items after run

    @Test
    @DisplayName("GetItemsConsumed reflects number of consumed items after run")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testGetItemsConsumedAfterConsumption() throws InterruptedException {
        for (int i = 1; i <= 5; i++) {
            queue.put("Item" + i);
        }
        queue.setProducerDone();

        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination, 0);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join();

        assertEquals(5, consumer.getItemsConsumed());
        assertEquals(5, destination.size());
    }

    // Multiple consumers with shared destination handle synchronization correctly

    @Test
    @DisplayName("Multiple consumers with shared destination handle synchronization correctly")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testMultipleConsumersSharedDestination() throws InterruptedException {
        for (int i = 1; i <= 20; i++) {
            queue.put("Item" + i);
        }
        queue.setProducerDone();

        Consumer<String> consumer1 = new Consumer<>("Consumer-1", queue, destination, 0);
        Consumer<String> consumer2 = new Consumer<>("Consumer-2", queue, destination, 0);

        Thread thread1 = new Thread(consumer1);
        Thread thread2 = new Thread(consumer2);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        int totalConsumed = consumer1.getItemsConsumed() + consumer2.getItemsConsumed();
        assertEquals(20, totalConsumed, "Both consumers together should consume all items");
        assertEquals(20, destination.size(), "All items should be stored in the shared destination");
        assertTrue(queue.isEmpty(), "Queue should be empty after all items are consumed");
    }

    // Consumer works correctly with different data types

    @Test
    @DisplayName("Consumer works correctly with different data types")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testConsumeDifferentTypes() throws InterruptedException {
        BlockingQueue<Integer> intQueue = new BlockingQueue<>(5);
        LinkedList<Integer> intDestination = new LinkedList<>();

        intQueue.put(1);
        intQueue.put(2);
        intQueue.put(3);
        intQueue.setProducerDone();

        Consumer<Integer> consumer = new Consumer<>("IntConsumer", intQueue, intDestination, 0);
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join();

        assertEquals(3, consumer.getItemsConsumed());
        assertEquals(Integer.valueOf(1), intDestination.get(0));
        assertEquals(Integer.valueOf(2), intDestination.get(1));
        assertEquals(Integer.valueOf(3), intDestination.get(2));
    }

    // Consumer works correctly with concurrent Producer

    @Test
    @DisplayName("Consumer works correctly with concurrent Producer")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testWithConcurrentProducer() throws InterruptedException {
        LinkedList<String> source = new LinkedList<>();
        for (int i = 1; i <= 15; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 20);
        Consumer<String> consumer = new Consumer<>("TestConsumer", queue, destination, 30);

        Thread producerThread = new Thread(producer);
        Thread consumerThread = new Thread(consumer);

        producerThread.start();
        consumerThread.start();

        producerThread.join();
        consumerThread.join();

        assertEquals(15, producer.getItemsProduced(), "Producer should produce all items from source");
        assertEquals(15, consumer.getItemsConsumed(), "Consumer should consume all produced items");
        assertEquals(15, destination.size(), "Destination should contain all items");
        assertTrue(source.isEmpty(), "Source should be empty after production");
        assertTrue(queue.isEmpty(), "Queue should be empty after consumption");
    }
}