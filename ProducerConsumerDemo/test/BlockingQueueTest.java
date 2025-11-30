import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * This class contains unit tests for the BlockingQueue class.
 * The tests are designed to cover the basic functionality of the BlockingQueue class.
 */
public class BlockingQueueTest {

    private BlockingQueue<String> queue;

    @BeforeEach
    public void setUp() {
        queue = new BlockingQueue<>(3);
    }

    // Basic construction and single-threaded behavior

    @Test
    @DisplayName("Constructor with valid capacity creates queue successfully")
    public void testConstructorWithValidCapacity() {
        BlockingQueue<Integer> q = new BlockingQueue<>(5);
        assertNotNull(q);
        assertEquals(5, q.getCapacity());
        assertEquals(0, q.size());
        assertTrue(q.isEmpty());
        assertFalse(q.isFull());
    }

    @Test
    @DisplayName("Constructor with zero capacity throws IllegalArgumentException")
    public void testConstructorWithZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new BlockingQueue<>(0));
    }

    @Test
    @DisplayName("Constructor with negative capacity throws IllegalArgumentException")
    public void testConstructorWithNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new BlockingQueue<>(-5));
    }

    // Put operation: inserts items, blocks when full

    @Test
    @DisplayName("Put single item into empty queue")
    public void testPutSingleItem() throws InterruptedException {
        queue.put("Item1");
        assertEquals(1, queue.size());
        assertFalse(queue.isEmpty());
        assertFalse(queue.isFull());
    }

    @Test
    @DisplayName("Put blocks when queue is full")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testPutBlocksWhenFull() throws Exception {
        // Fill the blocking queue
        queue.put("Item1");
        queue.put("Item2");
        queue.put("Item3");

        AtomicBoolean putBlocked = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);

        Thread producer = new Thread(() -> {
            try {
                latch.countDown();
                putBlocked.set(true);
                queue.put("Item4"); // This should block until an item is removed from the blocking queue
                putBlocked.set(false);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        latch.await();
        Thread.sleep(100); // Give time for the put method to reach the blocking state

        assertTrue(putBlocked.get(), "Put should be blocked when queue is full");

        // Unblock by removing an item from the blocking queue
        queue.take();
        Thread.sleep(100);

        assertFalse(putBlocked.get(), "Put should no longer be blocked after space is freed");
        producer.join();
    }

    @Test
    @DisplayName("Put is interrupted while waiting")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testPutInterrupted() throws Exception {
        // Fill the blocking queue
        queue.put("Item1");
        queue.put("Item2");
        queue.put("Item3");

        AtomicBoolean wasInterrupted = new AtomicBoolean(false);
        AtomicBoolean reachedAfterPut = new AtomicBoolean(false);

        Thread producer = new Thread(() -> {
            try {
                queue.put("Item4"); // This should block until an item is removed from the blocking queue
                // If we ever get here, the put method was not interrupted
                reachedAfterPut.set(true);
            } catch (InterruptedException e) {
                wasInterrupted.set(true);
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        Thread.sleep(100);
        producer.interrupt();
        producer.join();

        assertTrue(wasInterrupted.get(), "Producer thread should have been interrupted");
        assertFalse(reachedAfterPut.get(), "put() should not complete successfully when interrupted");
    }

    // Take operation: removes items, blocks when empty

    @Test
    @DisplayName("Take items in FIFO order")
    public void testTakeFIFOOrder() throws InterruptedException {
        queue.put("First");
        queue.put("Second");
        queue.put("Third");

        assertEquals("First", queue.take());
        assertEquals("Second", queue.take());
        assertEquals("Third", queue.take());
        assertTrue(queue.isEmpty());
    }

    @Test
    @DisplayName("Take blocks when queue is empty and producer not done")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testTakeBlocksWhenEmpty() throws Exception {
        AtomicBoolean takeBlocked = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);

        Thread consumer = new Thread(() -> {
            try {
                latch.countDown();
                takeBlocked.set(true);
                queue.take(); // This should block until an item is added to the blocking queue
                takeBlocked.set(false);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        consumer.start();
        latch.await();
        Thread.sleep(100);

        assertTrue(takeBlocked.get(), "Take should be blocked when queue is empty and producer not done");

        // Unblock by putting an item
        queue.put("Item1");
        Thread.sleep(100);

        assertFalse(takeBlocked.get(), "Take should no longer be blocked after item is put");
        consumer.join();
    }

    @Test
    @DisplayName("Take returns null when producer is done and queue is empty")
    public void testTakeReturnsNullWhenProducerDone() throws InterruptedException {
        queue.setProducerDone();
        assertNull(queue.take());
    }

    @Test
    @DisplayName("Take returns remaining items before returning null")
    public void testTakeReturnsRemainingItemsBeforeNull() throws InterruptedException {
        queue.put("Item1");
        queue.put("Item2");
        queue.setProducerDone();

        assertEquals("Item1", queue.take());
        assertEquals("Item2", queue.take());
        assertNull(queue.take());
    }

    @Test
    @DisplayName("Take is interrupted while waiting")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testTakeInterrupted() throws Exception {
        AtomicBoolean wasInterrupted = new AtomicBoolean(false);
        AtomicBoolean reachedAfterTake = new AtomicBoolean(false);

        Thread consumer = new Thread(() -> {
            try {
                queue.take(); // This should block until an item is added to the blocking queue
                // If we ever get here, take() was not interrupted
                reachedAfterTake.set(true);
            } catch (InterruptedException e) {
                wasInterrupted.set(true);
                Thread.currentThread().interrupt();
            }
        });

        consumer.start();
        Thread.sleep(100);
        consumer.interrupt();
        consumer.join();

        assertTrue(wasInterrupted.get(), "Consumer thread should have been interrupted");
        assertFalse(reachedAfterTake.get(), "take() should not complete successfully when interrupted");
    }

    // Producer Done: signals end of production

    @Test
    @DisplayName("SetProducerDone sets flag correctly")
    public void testSetProducerDone() {
        assertFalse(queue.isProducerDone());
        queue.setProducerDone();
        assertTrue(queue.isProducerDone());
    }

    @Test
    @DisplayName("SetProducerDone wakes up waiting consumers")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    public void testSetProducerDoneWakesConsumers() throws Exception {
        CountDownLatch consumerStarted = new CountDownLatch(1);
        CountDownLatch consumerFinished = new CountDownLatch(1);

        Thread consumer = new Thread(() -> {
            try {
                consumerStarted.countDown();
                String item = queue.take();
                assertNull(item, "When producer is done and queue is empty, take() should return null");
                consumerFinished.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        consumer.start();
        consumerStarted.await();
        Thread.sleep(100);

        queue.setProducerDone();

        assertTrue(consumerFinished.await(1, TimeUnit.SECONDS));
        consumer.join();
    }

    // Size and State: returns current size and checks if empty or full

    @Test
    @DisplayName("Size returns correct count after operations")
    public void testSize() throws InterruptedException {
        assertEquals(0, queue.size());

        queue.put("Item1");
        assertEquals(1, queue.size());

        queue.put("Item2");
        assertEquals(2, queue.size());

        queue.take();
        assertEquals(1, queue.size());

        queue.take();
        assertEquals(0, queue.size());
    }

    @Test
    @DisplayName("IsEmpty returns correct state")
    public void testIsEmpty() throws InterruptedException {
        assertTrue(queue.isEmpty());

        queue.put("Item1");
        assertFalse(queue.isEmpty());

        queue.take();
        assertTrue(queue.isEmpty());
    }

    @Test
    @DisplayName("IsFull returns correct state")
    public void testIsFull() throws InterruptedException {
        assertFalse(queue.isFull());

        queue.put("Item1");
        queue.put("Item2");
        assertFalse(queue.isFull());

        queue.put("Item3");
        assertTrue(queue.isFull());

        queue.take();
        assertFalse(queue.isFull());
    }

    @Test
    @DisplayName("GetCapacity returns correct capacity")
    public void testGetCapacity() {
        assertEquals(3, queue.getCapacity());

        BlockingQueue<String> largeQueue = new BlockingQueue<>(100);
        assertEquals(100, largeQueue.getCapacity());
    }

    // ToString: returns string representation of the queue

    @Test
    @DisplayName("ToString returns empty brackets for empty queue")
    public void testToStringEmpty() {
        assertEquals("[]", queue.toString());
    }

    @Test
    @DisplayName("ToString returns multiple items in order")
    public void testToStringMultipleItems() throws InterruptedException {
        queue.put("First");
        queue.put("Second");
        queue.put("Third");
        assertEquals("[First, Second, Third]", queue.toString());
    }

    @Test
    @DisplayName("ToString handles circular buffer correctly")
    public void testToStringCircularBuffer() throws InterruptedException {
        queue.put("Item1");
        queue.put("Item2");
        queue.put("Item3");

        queue.take(); // Remove Item1
        queue.take(); // Remove Item2

        queue.put("Item4");
        queue.put("Item5");

        assertEquals("[Item3, Item4, Item5]", queue.toString());
    }

    // Concurrent operations: multiple producers and consumers

    @Test
    @DisplayName("Multiple producers and consumers work correctly")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testMultipleProducersAndConsumers() throws Exception {
        final int ITEMS_PER_PRODUCER = 10;
        final int NUM_PRODUCERS = 3;
        final int NUM_CONSUMERS = 2;

        AtomicInteger producedCount = new AtomicInteger(0);
        AtomicInteger consumedCount = new AtomicInteger(0);

        Thread[] producers = new Thread[NUM_PRODUCERS];
        Thread[] consumers = new Thread[NUM_CONSUMERS];

        // Create producer threads
        for (int i = 0; i < NUM_PRODUCERS; i++) {
            final int id = i;
            producers[i] = new Thread(() -> {
                try {
                    for (int j = 0; j < ITEMS_PER_PRODUCER; j++) {
                        queue.put("P" + id + "-Item" + j);
                        producedCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Create consumer threads
        for (int i = 0; i < NUM_CONSUMERS; i++) {
            consumers[i] = new Thread(() -> {
                try {
                    while (true) {
                        String item = queue.take();
                        if (item == null) break;
                        consumedCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Start all producer and consumer threads
        for (Thread p : producers) p.start();
        for (Thread c : consumers) c.start();

        // Wait for all producers to finish
        for (Thread p : producers) p.join();
        queue.setProducerDone();

        // Wait for all consumers to finish
        for (Thread c : consumers) c.join();

        assertEquals(ITEMS_PER_PRODUCER * NUM_PRODUCERS, producedCount.get());
        assertEquals(producedCount.get(), consumedCount.get());
        assertTrue(queue.isEmpty());
    }

    // Edge case tests: queue with capacity 1

    @Test
    @DisplayName("Queue with capacity 1 works correctly")
    public void testCapacityOne() throws InterruptedException {
        BlockingQueue<String> smallQueue = new BlockingQueue<>(1);

        smallQueue.put("Item1");
        assertTrue(smallQueue.isFull());

        assertEquals("Item1", smallQueue.take());
        assertTrue(smallQueue.isEmpty());

        smallQueue.put("Item2");
        assertEquals("Item2", smallQueue.take());
    }

    @Test
    @DisplayName("Different data types work correctly")
    public void testDifferentTypes() throws InterruptedException {
        BlockingQueue<Integer> intQueue = new BlockingQueue<>(3);
        intQueue.put(1);
        intQueue.put(2);
        assertEquals(1, intQueue.take());
        assertEquals(2, intQueue.take());

        BlockingQueue<Double> doubleQueue = new BlockingQueue<>(3);
        doubleQueue.put(3.14);
        assertEquals(3.14, doubleQueue.take());
    }
}