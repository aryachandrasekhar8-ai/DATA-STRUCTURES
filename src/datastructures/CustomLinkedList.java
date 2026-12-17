package datastructures;

import model.FineRecord;

/**
 * Custom Singly Linked List implementation for storing FineRecords.
 * Implements CLO1 Linear Data Structures requirement without Java Collections.
 */
public class CustomLinkedList {

    public static class Node {
        public FineRecord data;
        public Node next;

        public Node(FineRecord data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public CustomLinkedList() {
        this.head = null;
        this.size = 0;
    }

    public Node getHead() {
        return head;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }

    /**
     * O(1) Insertion at head
     */
    public void insertAtBeginning(FineRecord record) {
        Node newNode = new Node(record);
        newNode.next = head;
        head = newNode;
        size++;
    }

    /**
     * O(n) Insertion at tail
     */
    public void insertAtEnd(FineRecord record) {
        Node newNode = new Node(record);
        if (head == null) {
            head = newNode;
        } else {
            Node curr = head;
            while (curr.next != null) {
                curr = curr.next;
            }
            curr.next = newNode;
        }
        size++;
    }

    /**
     * Insertion at specified 0-based index
     */
    public boolean insertAtPosition(FineRecord record, int position) {
        if (position < 0 || position > size) return false;
        if (position == 0) {
            insertAtBeginning(record);
            return true;
        }
        Node newNode = new Node(record);
        Node curr = head;
        for (int i = 0; i < position - 1; i++) {
            curr = curr.next;
        }
        newNode.next = curr.next;
        curr.next = newNode;
        size++;
        return true;
    }

    /**
     * Deletion by Fine ID
     */
    public FineRecord deleteByFineId(int fineId) {
        if (head == null) return null;

        if (head.data.getFineId() == fineId) {
            FineRecord deleted = head.data;
            head = head.next;
            size--;
            return deleted;
        }

        Node prev = head;
        Node curr = head.next;
        while (curr != null) {
            if (curr.data.getFineId() == fineId) {
                prev.next = curr.next;
                size--;
                return curr.data;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    /**
     * Search by Fine ID
     */
    public FineRecord searchByFineId(int fineId) {
        Node curr = head;
        while (curr != null) {
            if (curr.data.getFineId() == fineId) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    /**
     * Search by Vehicle Number
     */
    public FineRecord searchByVehicle(String vehicleNumber) {
        Node curr = head;
        while (curr != null) {
            if (curr.data.getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    /**
     * Returns an array of FineRecords for export/processing
     */
    public FineRecord[] toArray() {
        FineRecord[] arr = new FineRecord[size];
        Node curr = head;
        int i = 0;
        while (curr != null && i < size) {
            arr[i++] = curr.data;
            curr = curr.next;
        }
        return arr;
    }

    /**
     * Serializes linked list to JSON array
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder("[");
        Node curr = head;
        boolean first = true;
        while (curr != null) {
            if (!first) sb.append(",");
            sb.append(curr.data.toJson());
            first = false;
            curr = curr.next;
        }
        sb.append("]");
        return sb.toString();
    }
}
