/**
 *  This class is a custom implementation of a blocking queue using the wait/notify mechanism.
 * 
 * @param <T> the type of elements held in this queue
 */
public class BlockingQueue<T> {
    private final Object[] items;
    private int head;      // Index of the next item to remove
    private int tail;      // Index where next item will be added
    private int count;     // Number of items currently in the queue
    private final int capacity;
    
    private volatile boolean producerDone = false;
    
    /**
     * This constructor creates a blocking queue with the specified capacity.
     * 
     * @param capacity this value represents the maximum number of elements the queue can hold
     * @throws IllegalArgumentException if the capacity at initialization is less than 1
     */
    public BlockingQueue(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity;
        this.items = new Object[capacity];
        this.head = 0;
        this.tail = 0;
        this.count = 0;
    }
    
    /**
     * Inserts an item into the queue. If the queue is full, the calling
     * thread will wait until space becomes available.
     * 
     * @param item the item to be added to the queue
     * @throws InterruptedException if the calling thread is interrupted while waiting
     */
    public synchronized void put(T item) throws InterruptedException {
        // Wait while the queue is full
        while (count == capacity) {
            System.out.println("[BlockingQueue] Producer waiting (queue is full)");
            wait();
        }
        
        // Add the item to the queue
        items[tail] = item;
        tail = (tail + 1) % capacity;
        count++;
        
        // Print while still holding the lock for accurate ordering
        System.out.println("[BlockingQueue] Produced: " + item + " | BlockingQueue Data: " + this.toString());
        
        // Notify waiting consumers that an item is available
        notifyAll();
    }
    
    /**
     * Removes and returns an item from the queue. If the queue is empty 
     * and the producer is still active, the calling thread will wait until
     * an item becomes available or the producer signals completion.
     * 
     * @return the item removed from the queue, or null if producer is done and queue is empty
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @SuppressWarnings("unchecked")
    public synchronized T take() throws InterruptedException {
        // Wait while the queue is empty and producer is still active
        while (count == 0 && !producerDone) {
            System.out.println("[BlockingQueue] Consumer waiting (queue is empty)");
            wait();
        }
        
        // If queue is empty and producer is done, return null to signal completion
        if (count == 0 && producerDone) {
            return null;
        }
        
        // Remove the item from the queue
        T item = (T) items[head];
        items[head] = null; // Help GC
        head = (head + 1) % capacity;
        count--;
        
        // Print while still holding the lock for accurate ordering
        System.out.println("[BlockingQueue] Consumed: " + item + " | BlockingQueue Data: " + this.toString());
        
        // Notify waiting producers that space is available
        notifyAll();
        
        return item;
    }
    
    /**
     * Marks the producer as done. This signals consumers that no more
     * items will be added to the queue.
     */
    public synchronized void setProducerDone() {
        this.producerDone = true;
        notifyAll(); // Wake up any waiting consumers
    }
    
    /**
     * Returns whether the producer has signaled completion.
     * 
     * @return true if producer is done, false otherwise
     */
    public synchronized boolean isProducerDone() {
        return producerDone;
    }
    
    /**
     * Returns the current number of items in the queue.
     * 
     * @return the current number of items in the queue
     */
    public synchronized int size() {
        return count;
    }
    
    /**
     * Returns whether the queue is empty.
     * 
     * @return true if the queue is empty, false otherwise
     */
    public synchronized boolean isEmpty() {
        return count == 0;
    }
    
    /**
     * Returns whether the queue is full.
     * 
     * @return true if the queue is full, false otherwise
     */
    public synchronized boolean isFull() {
        return count == capacity;
    }
    
    /**
     * Returns the maximum capacity of the queue.
     * 
     * @return the maximum number of items the queue can hold
     */
    public int getCapacity() {
        return capacity;
    }
    
    /**
     * Returns a string representation of the queue contents.
     * 
     * @return a string showing the queue contents in brackets format
     */
    public synchronized String toString() {
        if (count == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder("[");
        int current = head;
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(items[current]);
            current = (current + 1) % capacity;
        }
        sb.append("]");
        return sb.toString();
    }
}

