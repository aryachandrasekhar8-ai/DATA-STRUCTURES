package datastructures;

/**
 * Generic Queue implemented using a Linked List (FIFO).
 * Satisfies Phase 1 requirement: "Implementing queue using linked list".
 */
public class CustomQueue<T> {

    public static class QueueNode<T> {
        public T data;
        public QueueNode<T> next;

        public QueueNode(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private QueueNode<T> front;
    private QueueNode<T> rear;
    private int size;

    public CustomQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    /**
     * O(1) Enqueue at rear of queue
     */
    public void enqueue(T item) {
        QueueNode<T> newNode = new QueueNode<>(item);
        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    /**
     * O(1) Dequeue from front of queue
     */
    public T dequeue() {
        if (isEmpty()) return null;
        T item = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return item;
    }

    /**
     * O(1) Peek front of queue
     */
    public T peek() {
        if (isEmpty()) return null;
        return front.data;
    }

    public QueueNode<T> getFront() {
        return front;
    }

    public void clear() {
        front = rear = null;
        size = 0;
    }
}
