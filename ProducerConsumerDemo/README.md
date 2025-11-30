# Producer-Consumer Pattern with Custom BlockingQueue

A comprehensive Java implementation of the producer-consumer pattern demonstrating thread synchronization and communication using wait/notify mechanisms. This project implements a custom `BlockingQueue` from scratch using low-level synchronization primitives, complete with JUnit tests and automation scripts.

## Project Structure

```
ProducerConsumerDemo/
├── src/
│   ├── BlockingQueue.java          # Custom thread-safe blocking queue with wait/notify
│   ├── Producer.java                # Producer thread implementation
│   ├── Consumer.java                # Consumer thread implementation
│   └── ProducerConsumerDemo.java   # Main demo application
├── test/
│   ├── BlockingQueueTest.java      # Comprehensive tests for BlockingQueue
│   ├── ProducerTest.java           # Tests for Producer class
│   ├── ConsumerTest.java           # Tests for Consumer class
│   └── ProducerConsumerDemoTest.java # Integration tests for main demo
├── lib/
│   └── junit-platform-console-standalone-1.10.1.jar  # JUnit 5 Platform (all-in-one)
├── out/                             # Compiled class files (generated)
├── compile.sh                       # Script to compile all files
├── run_demo.sh                      # Script to run the main demo
├── run_tests.sh                     # Script to run all unit tests
└── README.md                        # This file
```

## Key Features

- **Custom BlockingQueue**: Thread-safe blocking queue implementation using `synchronized`, `wait()`, and `notify()` mechanisms
- **Producer-Consumer Pattern**: Classic implementation with proper thread communication
- **Data Integrity**: Ensures all items are transferred from source to destination container
- **Graceful Termination**: Producer signals completion, consumer terminates properly
- **Comprehensive Testing**: Full JUnit test suite with 68 test cases
- **Automation Scripts**: Easy-to-use bash scripts for compilation and execution

## Prerequisites

- **Java JDK 8 or higher** installed
- **JUnit** (included in `lib/` folder as `junit-platform-console-standalone-1.10.1.jar`)
- **Bash shell** (for running scripts on Linux/Mac/Git Bash on Windows)

Verify Java installation:
```bash
java -version
javac -version
```

## Quick Start

### Using Scripts (Recommended)

```bash
# 1. Compile all files
./compile.sh

# 2. Run the main demo
./run_demo.sh

# 3. Run all tests
./run_tests.sh
```

### Manual Compilation and Execution

#### Step 1: Compile Source Files

```bash
# Create output directory
mkdir -p out

# Compile all source files
javac -d out src/*.java
```

#### Step 2: Run the Main Demo

```bash
java -cp out ProducerConsumerDemo
```

#### Step 3: Compile and Run Tests

```bash
# Compile test files
javac -d out -cp "out:lib/junit-platform-console-standalone-1.10.1.jar" test/*.java

# Run all tests
java -jar lib/junit-platform-console-standalone-1.10.1.jar --class-path out --scan-class-path --disable-banner
```

## Source Files Overview

### 1. BlockingQueue.java

A custom implementation of a thread-safe blocking queue using wait/notify mechanism.

**Key Methods:**
- `put(T item)` - Adds an item to the queue, blocks if queue is full
- `take()` - Removes and returns an item, blocks if queue is empty, returns `null` when producer is done
- `setProducerDone()` - Signals that no more items will be produced
- `size()` - Returns current number of items
- `isEmpty()` / `isFull()` - State checking methods
- `toString()` - Returns queue contents as `[Item-1, Item-2, ...]`

**Features:**
- Circular buffer implementation for efficient memory usage
- Thread-safe with synchronized methods
- Proper wait/notify for blocking behavior
- Producer-done signaling for graceful termination

### 2. Producer.java

Producer thread that reads items from a source `LinkedList` and places them into the `BlockingQueue`.

**Key Features:**
- Reads items from source `LinkedList` (thread-safe access)
- Places items into `BlockingQueue` using `put()`
- Configurable delay between productions
- Signals completion via `setProducerDone()`
- Tracks number of items produced
- Handles interruptions gracefully

**Output Format:**
```
[BlockingQueue] Produced: Item-1 | BlockingQueue size: [Item-1]
BlockingQueue-Producer finished producing all items
```

### 3. Consumer.java

Consumer thread that reads items from the `BlockingQueue` and stores them in a destination `LinkedList`.

**Key Features:**
- Reads items from `BlockingQueue` using `take()`
- Stores items in destination `LinkedList` (thread-safe access)
- Stops when `take()` returns `null` (producer done)
- Configurable delay between consumptions
- Tracks number of items consumed
- Handles interruptions gracefully

**Output Format:**
```
[BlockingQueue] Consumed: Item-1 | BlockingQueue size: []
Consumer finished consuming 10 items
```

### 4. ProducerConsumerDemo.java

Main demonstration class that orchestrates the producer-consumer pattern.

**What it does:**
1. Creates a source `LinkedList` with 10 items ("Item-1" through "Item-10")
2. Creates an empty destination `LinkedList`
3. Creates a `BlockingQueue` with capacity 3
4. Starts producer and consumer threads
5. Waits for both threads to complete
6. Displays results and verifies data integrity

**Output Format:**
```
BlockingQueue Implementation (Custom with wait/notify)

Starting both the producer and consumer threads...

BlockingQueue-Producer started
BlockingQueue-Consumer started

[BlockingQueue] Produced: Item-1 | BlockingQueue size: [Item-1]
[BlockingQueue] Consumed: Item-1 | BlockingQueue size: []
[BlockingQueue] Produced: Item-2 | BlockingQueue size: [Item-2]
[BlockingQueue] Consumed: Item-2 | BlockingQueue size: []
...

BlockingQueue-Producer finished producing all items
BlockingQueue-Consumer finished consuming 10 items

=== Results with BlockingQueue Implementation ===

The size of the source container: 0
The size of the destination container: 10
The size of the BlockingQueue: 0

✓ Success: All items were successfully transferred!
```

## Test Files Overview

### 1. BlockingQueueTest.java

Comprehensive test suite for the `BlockingQueue` class with **23 test methods**:

**Constructor Tests:**
- `testConstructorWithValidCapacity()` - Constructor with valid capacity creates queue successfully
- `testConstructorWithZeroCapacity()` - Constructor with zero capacity throws IllegalArgumentException
- `testConstructorWithNegativeCapacity()` - Constructor with negative capacity throws IllegalArgumentException

**Put Operation Tests:**
- `testPutSingleItem()` - Put single item into empty queue
- `testPutBlocksWhenFull()` - Put blocks when queue is full
- `testPutInterrupted()` - Put is interrupted while waiting

**Take Operation Tests:**
- `testTakeFIFOOrder()` - Take items in FIFO order
- `testTakeBlocksWhenEmpty()` - Take blocks when queue is empty and producer not done
- `testTakeReturnsNullWhenProducerDone()` - Take returns null when producer is done and queue is empty
- `testTakeReturnsRemainingItemsBeforeNull()` - Take returns remaining items before returning null
- `testTakeInterrupted()` - Take is interrupted while waiting

**Producer Done Tests:**
- `testSetProducerDone()` - SetProducerDone sets flag correctly
- `testSetProducerDoneWakesConsumers()` - SetProducerDone wakes up waiting consumers

**Size and State Tests:**
- `testSize()` - Size returns correct count after operations
- `testIsEmpty()` - IsEmpty returns correct state
- `testIsFull()` - IsFull returns correct state
- `testGetCapacity()` - GetCapacity returns correct capacity

**ToString Tests:**
- `testToStringEmpty()` - ToString returns empty brackets for empty queue
- `testToStringMultipleItems()` - ToString returns multiple items in order
- `testToStringCircularBuffer()` - ToString handles circular buffer correctly

**Concurrent Operations Tests:**
- `testMultipleProducersAndConsumers()` - Multiple producers and consumers work correctly

**Edge Case Tests:**
- `testCapacityOne()` - Queue with capacity 1 works correctly
- `testDifferentTypes()` - Different data types work correctly

### 2. ProducerTest.java

Test suite for the `Producer` class with **24 test methods**:

**Constructor Tests:**
- `testConstructorWithDefaultDelay()` - Constructor with default delay creates producer
- `testConstructorWithCustomDelay()` - Constructor with custom delay creates producer
- `testConstructorWithZeroDelay()` - Constructor with zero delay creates producer

**Basic Production Tests:**
- `testProduceSingleItem()` - Producer produces single item
- `testProduceMultipleItems()` - Producer produces multiple items
- `testProduceFromEmptySource()` - Producer handles empty source
- `testProduceFIFOOrder()` - Producer maintains FIFO order from source

**Delay Tests:**
- `testProductionDelay()` - Producer respects production delay
- `testZeroDelay()` - Producer with zero delay produces quickly

**Blocking Tests:**
- `testProducerBlocksWhenQueueFull()` - Producer blocks when queue is full

**Stop Method Tests:**
- `testStopMethod()` - Stop method stops producer early
- `testStopIdempotent()` - Stop method is idempotent

**Interrupt Tests:**
- `testProducerInterruption()` - Producer handles interruption gracefully
- `testInterruptWhileBlocked()` - Interruption while blocked on full queue

**Producer Done Tests:**
- `testProducerDoneSetAfterCompletion()` - Producer sets producerDone flag after completion
- `testProducerDoneWithEmptySource()` - Producer sets producerDone even with empty source

**GetItemsProduced Tests:**
- `testGetItemsProducedInitial()` - GetItemsProduced returns zero initially
- `testGetItemsProducedAfterProduction()` - GetItemsProduced returns correct count after production

**GetName Tests:**
- `testGetName()` - GetName returns correct name

**Thread Safety Tests:**
- `testMultipleProducersSharedSource()` - Multiple producers with shared source handle synchronization

**Edge Case Tests:**
- `testProduceNullItems()` - Producer with null items in source
- `testProduceDifferentTypes()` - Producer with different data types
- `testProduceLargeDataset()` - Producer with large dataset
- `testThreadName()` - Producer thread name is set correctly

### 3. ConsumerTest.java

Test suite for the `Consumer` class with **10 test methods**:

**Constructor Tests:**
- `testConstructorWithDefaultDelay()` - Constructor with default delay creates consumer with initial state
- `testGetName()` - GetName returns correct name

**Normal Consumption Tests:**
- `testConsumeMultipleItems()` - Consumer consumes multiple items and maintains FIFO order
- `testConsumerStopsImmediatelyWhenProducerDoneAndEmpty()` - Consumer stops immediately when queue is empty and producer done

**Blocking Tests:**
- `testConsumerBlocksWhenQueueEmpty()` - Consumer blocks when queue is empty and resumes when item is added

**Interrupt Tests:**
- `testInterruptWhileBlockedOnEmptyQueue()` - Consumer handles interruption while blocked on empty queue

**GetItemsConsumed Tests:**
- `testGetItemsConsumedAfterConsumption()` - GetItemsConsumed reflects number of consumed items after run

**Thread Safety Tests:**
- `testMultipleConsumersSharedDestination()` - Multiple consumers with shared destination handle synchronization correctly

**Data Type Tests:**
- `testConsumeDifferentTypes()` - Consumer works correctly with different data types

**Integration Tests:**
- `testWithConcurrentProducer()` - Consumer works correctly with concurrent Producer

### 4. ProducerConsumerDemoTest.java

Integration tests for the main demo with **11 test methods**:

**Main Method Tests:**
- `testMainExecutesSuccessfully()` - Main method executes without errors
- `testMainOutputContainsExpectedText()` - Main method prints results and success message

**BlockingQueue Unit Tests:**
- `testBlockingQueue_NewQueueIsEmpty()` - BlockingQueue: New queue should start empty
- `testBlockingQueue_FifoSingleThread()` - BlockingQueue: Put and take preserve FIFO order in single thread
- `testBlockingQueue_TakeBlocksUntilItemAvailable()` - BlockingQueue: take() blocks until an item is available
- `testBlockingQueue_PutBlocksWhenFull()` - BlockingQueue: put() blocks when queue is full until space becomes free

**Producer-Consumer Integration Tests:**
- `testSingleProducerSingleConsumer_AllItemsTransferred()` - Single Producer & Single Consumer transfer all items (basic scenario)
- `testProducerFasterThanConsumer()` - Producer faster than Consumer still transfers all items
- `testConsumerFasterThanProducer()` - Consumer faster than Producer still transfers all items
- `testSmallCapacityQueueBlockingBehaviorUnderLoad()` - Small-capacity queue exercises blocking behavior under load
- `testEmptySourceContainer_NoItemsTransferred()` - Empty source container results in no items being transferred


## Understanding the Implementation

### BlockingQueue - Wait/Notify Mechanism

The `BlockingQueue` class demonstrates proper thread synchronization:

```java
public synchronized void put(T item) throws InterruptedException {
    // Wait while queue is full
    while (count == capacity) {
        System.out.println("[BlockingQueue] Producer waiting (queue is full)");
        wait();  // Release lock and wait
    }
    // Add item when space available
    items[tail] = item;
    tail = (tail + 1) % capacity;  // Circular buffer
    count++;
    notifyAll();  // Wake up waiting consumers
}

public synchronized T take() throws InterruptedException {
    // Wait while queue is empty and producer is still active
    while (count == 0 && !producerDone) {
        System.out.println("[BlockingQueue] Consumer waiting (queue is empty)");
        wait();  // Release lock and wait
    }
    // If queue is empty and producer is done, return null
    if (count == 0 && producerDone) {
        return null;
    }
    // Take item when available
    T item = (T) items[head];
    items[head] = null;  // Help GC
    head = (head + 1) % capacity;  // Circular buffer
    count--;
    notifyAll();  // Wake up waiting producers
    return item;
}
```

### Key Synchronization Concepts Demonstrated

1. **synchronized keyword**: Ensures mutual exclusion for critical sections
2. **wait()**: Releases the monitor lock and puts thread in waiting state
3. **notifyAll()**: Wakes up all waiting threads to re-check conditions
4. **while loop for wait**: Guards against spurious wake-ups (essential!)
5. **Circular buffer**: Efficient queue implementation using modulo arithmetic
6. **Producer-done flag**: Allows graceful termination when producer finishes
7. **Null return**: Consumer knows when all items are consumed

### Thread Communication Flow

```
Producer Thread              BlockingQueue              Consumer Thread
-----------                  --------------             ---------------
source.removeFirst()  ────>  put(item)              ────>  take()
     |                        [waits if full]              [waits if empty]
     |                        notifyAll()                   notifyAll()
     |                        [Item-1, Item-2, ...]         destination.add()
     |
     └───> setProducerDone()  [producerDone = true]
                              notifyAll()
                              take() returns null  ────>  [consumer exits]
```

## Expected Output

### Main Demo Output

```
BlockingQueue Implementation (Custom with wait/notify)

Starting both the producer and consumer threads...

BlockingQueue-Producer started
BlockingQueue-Consumer started

[BlockingQueue] Produced: Item-1 | BlockingQueue size: [Item-1]
[BlockingQueue] Consumed: Item-1 | BlockingQueue size: []
[BlockingQueue] Produced: Item-2 | BlockingQueue size: [Item-2]
[BlockingQueue] Consumed: Item-2 | BlockingQueue size: []
[BlockingQueue] Produced: Item-3 | BlockingQueue size: [Item-3]
[BlockingQueue] Consumed: Item-3 | BlockingQueue size: []
[BlockingQueue] Produced: Item-4 | BlockingQueue size: [Item-4]
[BlockingQueue] Consumed: Item-4 | BlockingQueue size: []
[BlockingQueue] Produced: Item-5 | BlockingQueue size: [Item-5]
[BlockingQueue] Consumed: Item-5 | BlockingQueue size: []
[BlockingQueue] Produced: Item-6 | BlockingQueue size: [Item-6]
[BlockingQueue] Consumed: Item-6 | BlockingQueue size: []
[BlockingQueue] Produced: Item-7 | BlockingQueue size: [Item-7]
[BlockingQueue] Consumed: Item-7 | BlockingQueue size: []
[BlockingQueue] Produced: Item-8 | BlockingQueue size: [Item-8]
[BlockingQueue] Consumed: Item-8 | BlockingQueue size: []
[BlockingQueue] Produced: Item-9 | BlockingQueue size: [Item-9]
[BlockingQueue] Consumed: Item-9 | BlockingQueue size: []
[BlockingQueue] Produced: Item-10 | BlockingQueue size: [Item-10]
[BlockingQueue] Consumed: Item-10 | BlockingQueue size: []

BlockingQueue-Producer finished producing all items
BlockingQueue-Consumer finished consuming 10 items

=== Results with BlockingQueue Implementation ===

The size of the source container: 0
The size of the destination container: 10
The size of the BlockingQueue: 0

✓ Success: All items were successfully transferred!
```

### Test Output

When running tests, you'll see output like:

```
Running All Unit Tests
=========================================


Test run finished after 500 ms
[         7 containers found      ]
[         0 containers skipped    ]
[         7 containers started    ]
[         0 containers aborted    ]
[         7 containers successful ]
[         0 containers failed     ]
[        68 tests found           ]
[         0 tests skipped         ]
[        68 tests started         ]
[         0 tests aborted         ]
[        68 tests successful      ]
[         0 tests failed          ]


✓ All tests passed!

```

## Test Coverage

The comprehensive test suite covers:

### BlockingQueue Tests (23 tests)
- Constructor validation (valid, zero, negative capacity)
- Put operations (single item, blocking when full, interrupt handling)
- Take operations (FIFO order, blocking when empty, null return, interrupt handling)
- Producer-done signaling and consumer wake-up
- Size and state methods (size, isEmpty, isFull, getCapacity)
- ToString formatting (empty, multiple items, circular buffer)
- Multi-producer/multi-consumer concurrent operations
- Edge cases (capacity 1, different data types)

### Producer Tests (24 tests)
- Constructor variations (default, custom, zero delay)
- Basic production (single, multiple, empty source, FIFO order)
- Production delay behavior
- Blocking when queue is full
- Stop method functionality and idempotency
- Interrupt handling (during delay, while blocked)
- Producer-done flag setting
- GetItemsProduced counter accuracy
- Thread safety with shared source
- Edge cases (null items, different types, large datasets)

### Consumer Tests (10 tests)
- Constructor and initial state
- Normal consumption with FIFO order preservation
- Immediate stop when producer done and queue empty
- Blocking when queue empty and resuming on item arrival
- Interrupt handling while blocked
- GetItemsConsumed counter accuracy
- Thread safety with shared destination
- Different data types support
- Integration with concurrent Producer

### Integration Tests (11 tests)
- Main method execution and output validation
- BlockingQueue unit tests (empty state, FIFO, blocking behavior)
- Single producer-consumer complete transfer
- Producer faster than consumer scenario
- Consumer faster than producer scenario
- Small-capacity queue blocking under load
- Empty source container handling

## Troubleshooting

### "javac: command not found"
- Ensure JDK is installed and `JAVA_HOME` is set
- Add Java bin directory to PATH

### "JUnit JAR not found"
- Ensure `lib/junit-platform-console-standalone-1.10.1.jar` exists
- If missing, download from: https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.1/

### "Permission denied" when running scripts
```bash
chmod +x compile.sh run_demo.sh run_tests.sh
```


### ClassNotFoundException
- Ensure all files are compiled (`./compile.sh`)
- Verify classpath includes `out` and `out/test` directories
- Check that JUnit JAR is in `lib/` directory


