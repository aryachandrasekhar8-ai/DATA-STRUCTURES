package datastructures;

/**
 * Generic Stack implemented using a Linked List (LIFO).
 * Satisfies Phase 1 requirement: "Implementing stack using linked list".
 */
public class CustomStack<T> {

    public static class StackNode<T> {
        public T data;
        public StackNode<T> next;

        public StackNode(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private StackNode<T> top;
    private int size;

    public CustomStack() {
        this.top = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    /**
     * O(1) Push onto top of stack
     */
    public void push(T item) {
        StackNode<T> newNode = new StackNode<>(item);
        newNode.next = top;
        top = newNode;
        size++;
    }

    /**
     * O(1) Pop from top of stack
     */
    public T pop() {
        if (isEmpty()) return null;
        T item = top.data;
        top = top.next;
        size--;
        return item;
    }

    /**
     * O(1) Peek at top of stack
     */
    public T peek() {
        if (isEmpty()) return null;
        return top.data;
    }

    public StackNode<T> getTop() {
        return top;
    }

    /**
     * Clear stack
     */
    public void clear() {
        top = null;
        size = 0;
    }
}
