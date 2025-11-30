import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;

/**
 * This class contains unit tests for the Producer class.
 * The tests are designed to cover the basic functionality of the Producer class.
 */
public class ProducerTest {

    private LinkedList<String> source;
    private BlockingQueue<String> queue;

    @BeforeEach
    public void setUp() {
        source = new LinkedList<>();
        queue = new BlockingQueue<>(25);
    }

    // Basic construction and single-threaded behavior

    @Test
    @DisplayName("Constructor with default delay creates producer")
    public void testConstructorWithDefaultDelay() {
        Producer<String> producer = new Producer<>("TestProducer", source, queue);
        assertNotNull(producer);
        assertEquals("TestProducer", producer.getName());
        assertEquals(0, producer.getItemsProduced());
    }

    @Test
    @DisplayName("Constructor with custom delay creates producer")
    public void testConstructorWithCustomDelay() {
        Producer<String> producer = new Producer<>("TestProducer", source, queue, 50);
        assertNotNull(producer);
        assertEquals("TestProducer", producer.getName());
    }

    @Test
    @DisplayName("Constructor with zero delay creates producer")
    public void testConstructorWithZeroDelay() {
        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        assertNotNull(producer);
    }

    // Basic production: produces items, blocks when queue is full

    @Test
    @DisplayName("Producer produces single item")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProduceSingleItem() throws InterruptedException {
        source.add("Item1");

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals(1, producer.getItemsProduced());
        assertEquals(0, source.size());
        assertEquals(1, queue.size());
        assertTrue(queue.isProducerDone());
    }

    @Test
    @DisplayName("Producer produces multiple items")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProduceMultipleItems() throws InterruptedException {
        for (int i = 1; i <= 5; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals(5, producer.getItemsProduced());
        assertEquals(0, source.size());
        assertTrue(queue.isProducerDone());
    }

    @Test
    @DisplayName("Producer handles empty source")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProduceFromEmptySource() throws InterruptedException {
        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals(0, producer.getItemsProduced());
        assertTrue(queue.isProducerDone());
    }

    @Test
    @DisplayName("Producer maintains FIFO order from source")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProduceFIFOOrder() throws InterruptedException {
        source.add("First");
        source.add("Second");
        source.add("Third");

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals("First", queue.take());
        assertEquals("Second", queue.take());
        assertEquals("Third", queue.take());
    }

    // Delay: respects production delay

    @Test
    @DisplayName("Producer respects production delay")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testProductionDelay() throws InterruptedException {
        source.add("Item1");
        source.add("Item2");

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 200);
        Thread thread = new Thread(producer);

        long startTime = System.currentTimeMillis();
        thread.start();
        thread.join();
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        assertTrue(duration >= 400, "Production should take at least 400ms with 200ms delay per item");
        assertEquals(2, producer.getItemsProduced());
    }

    @Test
    @DisplayName("Producer with zero delay produces quickly")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testZeroDelay() throws InterruptedException {
        for (int i = 1; i <= 10; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);

        long startTime = System.currentTimeMillis();
        thread.start();
        thread.join();
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;
        assertTrue(duration < 1000, "Production with zero delay should be fast");
        assertEquals(10, producer.getItemsProduced());
    }

    // Blocking: blocks when queue is full

    @Test
    @DisplayName("Producer blocks when queue is full")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testProducerBlocksWhenQueueFull() throws InterruptedException {
        // Use a small queue to test blocking behavior
        BlockingQueue<String> smallQueue = new BlockingQueue<>(3);
        
        for (int i = 1; i <= 5; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, smallQueue, 0);
        Thread thread = new Thread(producer);
        thread.start();

        Thread.sleep(100); // Let producer fill the queue

        assertTrue(smallQueue.isFull());
        assertTrue(producer.getItemsProduced() >= 3, "Producer should have produced at least 3 items");

        // Consume items to unblock producer
        smallQueue.take();
        smallQueue.take();
        smallQueue.take();

        thread.join();
        assertEquals(5, producer.getItemsProduced());
    }

    // Stop method: stops producer early

    @Test
    @DisplayName("Stop method stops producer early")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testStopMethod() throws InterruptedException {
        for (int i = 1; i <= 100; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 50);
        Thread thread = new Thread(producer);
        thread.start();

        Thread.sleep(200); // Let it produce a few items
        producer.stop();
        thread.join();

        int produced = producer.getItemsProduced();
        assertTrue(produced < 100, "Producer should have stopped before producing all items");
        assertTrue(produced > 0, "Producer should have produced at least some items");
    }

    @Test
    @DisplayName("Stop method is idempotent")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testStopIdempotent() throws InterruptedException {
        source.add("Item1");

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();

        producer.stop();
        producer.stop(); // Call stop multiple times
        producer.stop();

        thread.join();
        // Should not throw exception
    }

    // Interrupt: handles interruption gracefully

    @Test
    @DisplayName("Producer handles interruption gracefully")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testProducerInterruption() throws InterruptedException {
        for (int i = 1; i <= 10; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 100);
        Thread thread = new Thread(producer);
        thread.start();

        Thread.sleep(150); // Let it start producing
        thread.interrupt();
        thread.join();

        assertTrue(queue.isProducerDone(), "Producer should mark itself as done after interruption");
        assertTrue(producer.getItemsProduced() > 0, "Producer should have produced at least one item");
    }

    @Test
    @DisplayName("Interruption while blocked on full queue")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testInterruptWhileBlocked() throws InterruptedException {
        for (int i = 1; i <= 10; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();

        Thread.sleep(100); // Queue should be full now
        thread.interrupt();
        thread.join();

        assertTrue(queue.isProducerDone());
    }

    // Producer Done: signals end of production

    @Test
    @DisplayName("Producer sets producerDone flag after completion")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProducerDoneSetAfterCompletion() throws InterruptedException {
        source.add("Item1");
        source.add("Item2");

        assertFalse(queue.isProducerDone());

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertTrue(queue.isProducerDone());
    }

    @Test
    @DisplayName("Producer sets producerDone even with empty source")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProducerDoneWithEmptySource() throws InterruptedException {
        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertTrue(queue.isProducerDone());
    }

    // GetItemsProduced: returns the number of items produced

    @Test
    @DisplayName("GetItemsProduced returns zero initially")
    public void testGetItemsProducedInitial() {
        Producer<String> producer = new Producer<>("TestProducer", source, queue);
        assertEquals(0, producer.getItemsProduced());
    }

    @Test
    @DisplayName("GetItemsProduced returns correct count after production")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testGetItemsProducedAfterProduction() throws InterruptedException {
        for (int i = 1; i <= 7; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals(7, producer.getItemsProduced());
    }

    // GetName: returns the name of the producer

    @Test
    @DisplayName("GetName returns correct name")
    public void testGetName() {
        Producer<String> producer = new Producer<>("MyProducer", source, queue);
        assertEquals("MyProducer", producer.getName());
    }

    // Thread safety: multiple producers with shared source handle synchronization

    @Test
    @DisplayName("Multiple producers with shared source handle synchronization")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testMultipleProducersSharedSource() throws InterruptedException {
        for (int i = 1; i <= 20; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer1 = new Producer<>("Producer-1", source, queue, 0);
        Producer<String> producer2 = new Producer<>("Producer-2", source, queue, 0);

        Thread thread1 = new Thread(producer1);
        Thread thread2 = new Thread(producer2);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        int totalProduced = producer1.getItemsProduced() + producer2.getItemsProduced();
        assertEquals(20, totalProduced, "Both producers should produce all items without duplication");
        assertEquals(0, source.size(), "Source should be empty");
    }

    // Edge case tests: producer with null items in source, producer with different data types

    @Test
    @DisplayName("Producer with null items in source")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProduceNullItems() throws InterruptedException {
        source.add("Item1");
        source.add(null);
        source.add("Item3");

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals(3, producer.getItemsProduced());
        assertEquals("Item1", queue.take());
        assertNull(queue.take());
        assertEquals("Item3", queue.take());
    }

    @Test
    @DisplayName("Producer with different data types")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testProduceDifferentTypes() throws InterruptedException {
        LinkedList<Integer> intSource = new LinkedList<>();
        BlockingQueue<Integer> intQueue = new BlockingQueue<>(5);

        intSource.add(1);
        intSource.add(2);
        intSource.add(3);

        Producer<Integer> producer = new Producer<>("IntProducer", intSource, intQueue, 0);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join();

        assertEquals(3, producer.getItemsProduced());
        assertEquals(1, intQueue.take());
        assertEquals(2, intQueue.take());
        assertEquals(3, intQueue.take());
    }

    @Test
    @DisplayName("Producer with large dataset")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    public void testProduceLargeDataset() throws InterruptedException {
        final int LARGE_SIZE = 1000;
        for (int i = 0; i < LARGE_SIZE; i++) {
            source.add("Item" + i);
        }

        Producer<String> producer = new Producer<>("TestProducer", source, queue, 0);

        // Start consumer thread to prevent blocking
        Thread consumerThread = new Thread(() -> {
            try {
                while (!queue.isProducerDone() || !queue.isEmpty()) {
                    queue.take();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread producerThread = new Thread(producer);

        producerThread.start();
        consumerThread.start();

        producerThread.join();
        consumerThread.join();

        assertEquals(LARGE_SIZE, producer.getItemsProduced());
    }

    @Test
    @DisplayName("Producer thread name is set correctly")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testThreadName() throws InterruptedException {
        source.add("Item1");

        Producer<String> producer = new Producer<>("CustomProducer", source, queue, 0);
        Thread thread = new Thread(producer, "CustomProducer");
        thread.start();
        thread.join();

        assertEquals("CustomProducer", producer.getName());
    }
}