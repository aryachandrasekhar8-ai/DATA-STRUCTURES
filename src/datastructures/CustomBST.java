package datastructures;

import model.FineRecord;

/**
 * Custom Binary Search Tree (BST) for fine record management.
 * Keyed by Fine ID.
 * Implements Phase 2 requirements:
 * - Structured binary tree data storage
 * - Tree traversals (In-order, Pre-order, Post-order)
 * - BST efficient search and retrieval
 */
public class CustomBST {

    public static class BSTNode {
        public FineRecord data;
        public BSTNode left;
        public BSTNode right;

        public BSTNode(FineRecord data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"fineId\":").append(data.getFineId()).append(",");
            sb.append("\"vehicleNumber\":\"").append(escape(data.getVehicleNumber())).append("\",");
            sb.append("\"driverName\":\"").append(escape(data.getDriverName())).append("\",");
            sb.append("\"violationType\":\"").append(escape(data.getViolationType())).append("\",");
            sb.append("\"fineAmount\":").append(data.getFineAmount()).append(",");
            sb.append("\"status\":\"").append(escape(data.getStatus())).append("\",");
            sb.append("\"left\":").append(left == null ? "null" : left.toJson()).append(",");
            sb.append("\"right\":").append(right == null ? "null" : right.toJson());
            sb.append("}");
            return sb.toString();
        }

        private static String escape(String s) {
            if (s == null) return "";
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
        }
    }

    private BSTNode root;
    private int size;

    public CustomBST() {
        this.root = null;
        this.size = 0;
    }

    public BSTNode getRoot() {
        return root;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Insert a record into the BST keyed by fineId
     */
    public void insert(FineRecord record) {
        root = insertRec(root, record);
    }

    private BSTNode insertRec(BSTNode current, FineRecord record) {
        if (current == null) {
            size++;
            return new BSTNode(record);
        }

        if (record.getFineId() < current.data.getFineId()) {
            current.left = insertRec(current.left, record);
        } else if (record.getFineId() > current.data.getFineId()) {
            current.right = insertRec(current.right, record);
        } else {
            // Duplicate ID: update record
            current.data = record;
        }
        return current;
    }

    /**
     * O(log n) average search by fineId
     */
    public FineRecord search(int fineId) {
        BSTNode current = root;
        while (current != null) {
            if (fineId == current.data.getFineId()) {
                return current.data;
            } else if (fineId < current.data.getFineId()) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    /**
     * Delete a fine record from BST by fineId
     */
    public void delete(int fineId) {
        root = deleteRec(root, fineId);
    }

    private BSTNode deleteRec(BSTNode current, int fineId) {
        if (current == null) return null;

        if (fineId < current.data.getFineId()) {
            current.left = deleteRec(current.left, fineId);
        } else if (fineId > current.data.getFineId()) {
            current.right = deleteRec(current.right, fineId);
        } else {
            // Node to delete found
            size--;
            // Case 1: Leaf or single child
            if (current.left == null) return current.right;
            if (current.right == null) return current.left;

            // Case 2: Two children -> find in-order successor (min in right subtree)
            BSTNode successor = findMin(current.right);
            current.data = successor.data;
            current.right = deleteRec(current.right, successor.data.getFineId());
            size++; // Compensate since recursive call decremented
        }
        return current;
    }

    private BSTNode findMin(BSTNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    /**
     * In-Order Traversal (Left, Root, Right) -> yields ascending Fine IDs
     */
    public FineRecord[] inOrderTraversal() {
        FineRecord[] result = new FineRecord[size];
        int[] index = new int[]{0};
        inOrderRec(root, result, index);
        return result;
    }

    private void inOrderRec(BSTNode node, FineRecord[] arr, int[] index) {
        if (node != null) {
            inOrderRec(node.left, arr, index);
            if (index[0] < arr.length) arr[index[0]++] = node.data;
            inOrderRec(node.right, arr, index);
        }
    }

    /**
     * Pre-Order Traversal (Root, Left, Right)
     */
    public FineRecord[] preOrderTraversal() {
        FineRecord[] result = new FineRecord[size];
        int[] index = new int[]{0};
        preOrderRec(root, result, index);
        return result;
    }

    private void preOrderRec(BSTNode node, FineRecord[] arr, int[] index) {
        if (node != null) {
            if (index[0] < arr.length) arr[index[0]++] = node.data;
            preOrderRec(node.left, arr, index);
            preOrderRec(node.right, arr, index);
        }
    }

    /**
     * Post-Order Traversal (Left, Right, Root)
     */
    public FineRecord[] postOrderTraversal() {
        FineRecord[] result = new FineRecord[size];
        int[] index = new int[]{0};
        postOrderRec(root, result, index);
        return result;
    }

    private void postOrderRec(BSTNode node, FineRecord[] arr, int[] index) {
        if (node != null) {
            postOrderRec(node.left, arr, index);
            postOrderRec(node.right, arr, index);
            if (index[0] < arr.length) arr[index[0]++] = node.data;
        }
    }

    public String toJsonTree() {
        if (root == null) return "null";
        return root.toJson();
    }
}
