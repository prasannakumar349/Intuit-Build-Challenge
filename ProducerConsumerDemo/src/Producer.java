import java.util.LinkedList;

/**
 * Producer thread that reads items from a source container and places them
 * into a blocking queue for the consumer to process.
 */
public class Producer<T> implements Runnable {
    private final LinkedList<T> source;
    private final BlockingQueue<T> queue;
    private final String name;
    private final long produceDelayMs;
    private volatile boolean running = true;
    private int itemsProduced = 0;
    
    public Producer(String name, LinkedList<T> source, BlockingQueue<T> queue) {
        this(name, source, queue, 100);
    }
    
    public Producer(String name, LinkedList<T> source, BlockingQueue<T> queue, long produceDelayMs) {
        this.name = name;
        this.source = source;
        this.queue = queue;
        this.produceDelayMs = produceDelayMs;
    }
    
    @Override
    public void run() {
        try {
            while (running) {
                T item;
                synchronized (source) {
                    if (source.isEmpty()) {
                        break;
                    }
                    item = source.removeFirst();
                }
                
                queue.put(item);
                itemsProduced++;
                
                if (produceDelayMs > 0) {
                    Thread.sleep(produceDelayMs);
                }
            }
            
            queue.setProducerDone();
            System.out.println(name + " finished producing all items");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[" + name + "] Interrupted!");
            queue.setProducerDone();
        }
    }
    
    public void stop() {
        running = false;
    }
    
    public int getItemsProduced() {
        return itemsProduced;
    }
    
    public String getName() {
        return name;
    }
}
