import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Timeout;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;


public class ProducerConsumerDemoTest {

    // For capturing System.out in the main method tests
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach
    void setUpStreams() {
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
        outContent.reset();
    }

    // Main method executes without errors

    @Test
    @DisplayName("Main method executes without errors")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testMainExecutesSuccessfully() {
        assertDoesNotThrow(() -> ProducerConsumerDemo.main(new String[]{}));
    }

    @Test
    @DisplayName("Main method prints results and success message")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testMainOutputContainsExpectedText() {
        ProducerConsumerDemo.main(new String[]{});

        String output = outContent.toString();

        // Intro/header lines should be present in the output
        assertTrue(
                output.contains("BlockingQueue Implementation (Custom with wait/notify)"),
                "Output should mention BlockingQueue implementation"
        );
        assertTrue(
                output.contains("Starting both the producer and consumer threads"),
                "Output should mention starting threads"
        );

        // Results section should be present in the output
        assertTrue(
                output.contains("=== Results with BlockingQueue Implementation ==="),
                "Output should contain results section header"
        );
        assertTrue(
                output.contains("The size of the source container:"),
                "Output should print source size"
        );
        assertTrue(
                output.contains("The size of the destination container:"),
                "Output should print destination size"
        );
        assertTrue(
                output.contains("The size of the BlockingQueue:"),
                "Output should print queue size"
        );

        // Final success check should be present in the output
        assertTrue(
                output.contains("✓ Success: All items were successfully transferred!"),
                "Output should indicate success when all items transferred"
        );
    }

    // Unit tests for BlockingQueue: similar blocking behavior tests

    @Test
    @DisplayName("BlockingQueue: New queue should start empty")
    void testBlockingQueue_NewQueueIsEmpty() {
        BlockingQueue<String> queue = new BlockingQueue<>(3);

        assertTrue(queue.isEmpty(), "New queue should be empty");
        assertEquals(0, queue.size(), "New queue size should be 0");
    }

    @Test
    @DisplayName("BlockingQueue: Put and take preserve FIFO order in single thread")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testBlockingQueue_FifoSingleThread() throws InterruptedException {
        BlockingQueue<String> queue = new BlockingQueue<>(3);

        queue.put("A");
        queue.put("B");
        queue.put("C");

        assertEquals(3, queue.size());

        String first = queue.take();
        String second = queue.take();
        String third = queue.take();

        assertEquals("A", first);
        assertEquals("B", second);
        assertEquals("C", third);
        assertTrue(queue.isEmpty(), "Queue should be empty after taking all elements");
    }

    @Test
    @DisplayName("BlockingQueue: take() blocks until an item is available")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testBlockingQueue_TakeBlocksUntilItemAvailable() throws Exception {
        BlockingQueue<String> queue = new BlockingQueue<>(3);

        List<String> consumed = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch takenLatch = new CountDownLatch(1);

        Thread consumerThread = new Thread(() -> {
            try {
                // Should block here until we call the put method
                String value = queue.take();
                consumed.add(value);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                takenLatch.countDown();
            }
        }, "BlockingQueueTest-Consumer");

        consumerThread.start();

        // Let consumer start and block on the take method
        Thread.sleep(150);
        assertTrue(consumed.isEmpty(), "Nothing should be consumed yet while queue is empty");

        // Now add an item to the blocking queue
        queue.put("X");

        // Now consumer should wake up and consume the item
        assertTrue(takenLatch.await(800, TimeUnit.MILLISECONDS),
                   "Consumer did not finish in time");
        assertEquals(1, consumed.size());
        assertEquals("X", consumed.get(0));
        assertTrue(queue.isEmpty(), "Queue should be empty after taking X");
    }

    @Test
    @DisplayName("BlockingQueue: put() blocks when queue is full until space becomes free")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testBlockingQueue_PutBlocksWhenFull() throws Exception {
        BlockingQueue<String> queue = new BlockingQueue<>(1);

        // Fill blocking queue to capacity
        queue.put("first");
        assertEquals(1, queue.size());

        CountDownLatch secondPutStarted = new CountDownLatch(1);
        CountDownLatch secondPutFinished = new CountDownLatch(1);

        Thread producerThread = new Thread(() -> {
            try {
                secondPutStarted.countDown();
                // This call should block until we remove an item from the blocking queue
                queue.put("second");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                secondPutFinished.countDown();
            }
        }, "BlockingQueueTest-Producer");

        producerThread.start();

        // Ensure second put has actually started by checking the secondPutStarted latch
        assertTrue(secondPutStarted.await(300, TimeUnit.MILLISECONDS),
                   "Second put did not start in time");

        // Producer should be blocked, blocking queue still full
        Thread.sleep(150);
        assertEquals(1, queue.size(), "Queue should still be full");
        assertTrue(producerThread.isAlive(), "Producer should still be blocked on put()");

        // Now make space by removing an item from the blocking queue
        String taken = queue.take();
        assertEquals("first", taken);

        // Now second put should complete by checking the secondPutFinished latch
        assertTrue(secondPutFinished.await(800, TimeUnit.MILLISECONDS),
                   "Second put did not finish after space became available");
        assertEquals(1, queue.size(), "Queue should contain the second element now");

        String second = queue.take();
        assertEquals("second", second);
        assertTrue(queue.isEmpty());
    }

   

    @Test
    @DisplayName("Single Producer & Single Consumer transfer all items (basic scenario)")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testSingleProducerSingleConsumer_AllItemsTransferred() throws InterruptedException {
        LinkedList<String> source = new LinkedList<>();
        for (int i = 1; i <= 10; i++) {
            source.add("Item-" + i);
        }
        // snapshot before producer mutates the source container
        List<String> initialSourceSnapshot = List.copyOf(source);

        LinkedList<String> destination = new LinkedList<>();
        BlockingQueue<String> sharedQueue = new BlockingQueue<>(3);

        Producer<String> producer = new Producer<>(
                "Producer-1",
                source,
                sharedQueue,
                10 // small delay between productions
        );

        Consumer<String> consumer = new Consumer<>(
                "Consumer-1",
                sharedQueue,
                destination,
                15 // small delay between consumptions
        );

        Thread producerThread = new Thread(producer, "Producer-1-Thread");
        Thread consumerThread = new Thread(consumer, "Consumer-1-Thread");

        producerThread.start();
        consumerThread.start();

        producerThread.join(5000);
        consumerThread.join(5000);

        assertFalse(producerThread.isAlive(), "Producer thread should finish");
        assertFalse(consumerThread.isAlive(), "Consumer thread should finish");

        assertEquals(10, destination.size());
        assertEquals(10, consumer.getItemsConsumed());
        assertEquals(initialSourceSnapshot, destination, "Order should be preserved");
        assertTrue(sharedQueue.isEmpty(), "Queue must be empty at the end");
    }

    @Test
    @DisplayName("Producer faster than Consumer still transfers all items")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testProducerFasterThanConsumer() throws InterruptedException {
        LinkedList<String> source = new LinkedList<>();
        for (int i = 1; i <= 8; i++) {
            source.add("Item-" + i);
        }
        List<String> initialSourceSnapshot = List.copyOf(source);

        LinkedList<String> destination = new LinkedList<>();
        BlockingQueue<String> sharedQueue = new BlockingQueue<>(2); // small capacity for the blocking queue

        // Very fast producer, slower consumer: producer produces items faster than the consumer consumes them
        Producer<String> producer = new Producer<>(
                "Fast-Producer",
                source,
                sharedQueue,
                1   // 1 ms delay between productions
        );

        Consumer<String> consumer = new Consumer<>(
                "Slow-Consumer",
                sharedQueue,
                destination,
                30  // 30 ms delay between consumptions
        );

        Thread producerThread = new Thread(producer, "Fast-Producer-Thread");
        Thread consumerThread = new Thread(consumer, "Slow-Consumer-Thread");

        producerThread.start();
        consumerThread.start();

        producerThread.join(5000);
        consumerThread.join(5000);

        assertFalse(producerThread.isAlive());
        assertFalse(consumerThread.isAlive());

        assertEquals(8, destination.size(), "All produced items must be consumed");
        assertEquals(8, consumer.getItemsConsumed());
        assertEquals(initialSourceSnapshot, destination);
        assertTrue(sharedQueue.isEmpty());
    }

    @Test
    @DisplayName("Consumer faster than Producer still transfers all items")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testConsumerFasterThanProducer() throws InterruptedException {
        LinkedList<String> source = new LinkedList<>();
        for (int i = 1; i <= 7; i++) {
            source.add("Item-" + i);
        }
        List<String> initialSourceSnapshot = List.copyOf(source);

        LinkedList<String> destination = new LinkedList<>();
        BlockingQueue<String> sharedQueue = new BlockingQueue<>(3);

        // Slower producer, faster consumer: producer produces items slower than the consumer consumes them
        Producer<String> producer = new Producer<>(
                "Slow-Producer",
                source,
                sharedQueue,
                25 // 25 ms delay between productions
        );

        Consumer<String> consumer = new Consumer<>(
                "Fast-Consumer",
                sharedQueue,
                destination,
                1 // 1 ms delay between consumptions
        );

        Thread producerThread = new Thread(producer, "Slow-Producer-Thread");
        Thread consumerThread = new Thread(consumer, "Fast-Consumer-Thread");

        producerThread.start();
        consumerThread.start();

        producerThread.join(5000);
        consumerThread.join(5000);

        assertFalse(producerThread.isAlive());
        assertFalse(consumerThread.isAlive());

        assertEquals(7, destination.size());
        assertEquals(7, consumer.getItemsConsumed());
        assertEquals(initialSourceSnapshot, destination);
        assertTrue(sharedQueue.isEmpty());
    }

    @Test
    @DisplayName("Small-capacity queue exercises blocking behavior under load")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testSmallCapacityQueueBlockingBehaviorUnderLoad() throws InterruptedException {
        LinkedList<String> source = new LinkedList<>();
        for (int i = 1; i <= 12; i++) {
            source.add("Item-" + i);
        }
        List<String> initialSourceSnapshot = List.copyOf(source);

        LinkedList<String> destination = new LinkedList<>();

        // Capacity 2 forces producer to block when the blocking queue is full
        BlockingQueue<String> sharedQueue = new BlockingQueue<>(2);

        Producer<String> producer = new Producer<>(
                "Producer-SmallQueue",
                source,
                sharedQueue,
                5
        );

        Consumer<String> consumer = new Consumer<>(
                "Consumer-SmallQueue",
                sharedQueue,
                destination,
                10
        );

        Thread producerThread = new Thread(producer, "Producer-SmallQueue-Thread");
        Thread consumerThread = new Thread(consumer, "Consumer-SmallQueue-Thread");

        producerThread.start();
        consumerThread.start();

        producerThread.join(5000);
        consumerThread.join(5000);

        assertFalse(producerThread.isAlive());
        assertFalse(consumerThread.isAlive());

        assertEquals(12, destination.size());
        assertEquals(12, consumer.getItemsConsumed());
        assertEquals(initialSourceSnapshot, destination);
        assertTrue(sharedQueue.isEmpty(), "Queue should be empty at end, proving correct coordination");
    }

    @Test
    @DisplayName("Empty source container results in no items being transferred")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testEmptySourceContainer_NoItemsTransferred() throws InterruptedException {
        LinkedList<String> source = new LinkedList<>(); // empty
        LinkedList<String> destination = new LinkedList<>();
        BlockingQueue<String> sharedQueue = new BlockingQueue<>(3);

        Producer<String> producer = new Producer<>(
                "Empty-Producer",
                source,
                sharedQueue,
                5
        );

        Consumer<String> consumer = new Consumer<>(
                "Empty-Consumer",
                sharedQueue,
                destination,
                5
        );

        Thread producerThread = new Thread(producer, "Empty-Producer-Thread");
        Thread consumerThread = new Thread(consumer, "Empty-Consumer-Thread");

        producerThread.start();
        consumerThread.start();

        producerThread.join(2000);
        consumerThread.join(2000);

        assertFalse(producerThread.isAlive());
        assertFalse(consumerThread.isAlive());

        assertEquals(0, destination.size(), "Destination should remain empty");
        assertEquals(0, consumer.getItemsConsumed(), "No items should be consumed");
        assertTrue(sharedQueue.isEmpty(), "Queue should remain empty");
    }
}