import java.util.PriorityQueue;

public class MyMinHeap<T extends Comparable<T>> {
    private PriorityQueue<T> pq = new PriorityQueue<>();

    public void insert(T item) { 
        pq.add(item); 
    }

    public T deleteMin() { 
        return pq.poll(); 
    }

    public boolean isEmpty() { 
        return pq.isEmpty(); 
    }

    // This version accepts two arguments to satisfy Dijkstra.java
    public void decreaseKey(T oldItem, T newItem) {
        pq.remove(oldItem);
        pq.add(newItem);
    }
}