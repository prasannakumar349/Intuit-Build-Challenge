import java.util.LinkedList;

/**
 * Consumer thread that reads items from a blocking queue and stores them
 * in a destination container.
 */
public class Consumer<T> implements Runnable {
    private final BlockingQueue<T> queue;
    private final LinkedList<T> destination;
    private final String name;
    private final long consumeDelayMs;
    private volatile boolean running = true;
    private int itemsConsumed = 0;
    
    public Consumer(String name, BlockingQueue<T> queue, LinkedList<T> destination) {
        this(name, queue, destination, 150);
    }
    
    public Consumer(String name, BlockingQueue<T> queue, LinkedList<T> destination, long consumeDelayMs) {
        this.name = name;
        this.queue = queue;
        this.destination = destination;
        this.consumeDelayMs = consumeDelayMs;
    }
    
    @Override
    public void run() {
        try {
            while (running) {
                T item = queue.take();
                
                if (item == null) {
                    break;
                }
                
                synchronized (destination) {
                    destination.add(item);
                }
                itemsConsumed++;
                
                if (consumeDelayMs > 0) {
                    Thread.sleep(consumeDelayMs);
                }
            }
            
            System.out.println(name + " finished consuming " + itemsConsumed + " items");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[" + name + "] Interrupted!");
        }
    }
    
    public void stop() {
        running = false;
    }
    
    public int getItemsConsumed() {
        return itemsConsumed;
    }
    
    public String getName() {
        return name;
    }
}
