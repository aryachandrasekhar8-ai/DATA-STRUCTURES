import java.util.Scanner;

/**
 * ============================================================================
 * DATA STRUCTURES & ALGORITHMS PRACTICAL - PHASE 1
 * PROJECT TOPIC: TRAFFIC FINE MANAGEMENT SYSTEM
 * ============================================================================
 * 
 * Requirements Covered:
 * 1. Defining project input data (Records & Elements)
 * 2. Implementing custom Singly Linked List for record storage (No built-in collections)
 * 3. Performing basic Linked List operations (Insert, Delete, Traverse, Search)
 * 4. Implementing custom Stack and Queue using Linked List:
 *      - Stack: Undo / Action Rollback mechanism
 *      - Queue: Citizen Dispute / Appeal processing FIFO line
 * 5. Applying Stack for Expression Handling:
 *      - Balanced Parentheses checking
 *      - Infix to Postfix conversion
 *      - Postfix expression evaluation for dynamic penalty formulas
 * ============================================================================
 */

// ============================================================================
// 1. PROJECT INPUT DATA (DATA STRUCTURES & RECORD DEFINITIONS)
// ============================================================================

/**
 * FineRecord: Represents an individual traffic violation fine.
 */
class FineRecord {
    int fineId;              // Unique fine ticket ID (e.g., 1001)
    String vehicleNumber;    // Vehicle registration number (e.g., "KA-05-NB-4421")
    String driverName;       // Name of the violator/driver
    String violationType;    // Violation: Speeding, Red Light, No Helmet, Drunk Driving
    double fineAmount;       // Fine amount in currency units
    String date;             // Date of violation (YYYY-MM-DD)
    String status;           // UNPAID, PAID, CONTESTED

    public FineRecord(int fineId, String vehicleNumber, String driverName, 
                      String violationType, double fineAmount, String date, String status) {
        this.fineId = fineId;
        this.vehicleNumber = vehicleNumber;
        this.driverName = driverName;
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.date = date;
        this.status = status;
    }

    // Copy constructor (useful for stack undo)
    public FineRecord(FineRecord other) {
        this.fineId = other.fineId;
        this.vehicleNumber = other.vehicleNumber;
        this.driverName = other.driverName;
        this.violationType = other.violationType;
        this.fineAmount = other.fineAmount;
        this.date = other.date;
        this.status = other.status;
    }

    @Override
    public String toString() {
        return String.format("| %-6d | %-15s | %-16s | %-16s | %-10.2f | %-10s | %-9s |",
                fineId, vehicleNumber, driverName, violationType, fineAmount, date, status);
    }
}

/**
 * DisputeAppeal: Record used in the Queue for handling citizen disputes/appeals.
 */
class DisputeAppeal {
    int appealId;
    int fineId;
    String citizenName;
    String reason;

    public DisputeAppeal(int appealId, int fineId, String citizenName, String reason) {
        this.appealId = appealId;
        this.fineId = fineId;
        this.citizenName = citizenName;
        this.reason = reason;
    }

    @Override
    public String toString() {
        return String.format("[Appeal #%d] Fine ID: %d | Citizen: %s | Reason: %s",
                appealId, fineId, citizenName, reason);
    }
}


// ============================================================================
// 2. LINKED LIST NODE AND IMPLEMENTATION FOR DATA STORAGE
// ============================================================================

/**
 * Node for the Singly Linked List holding FineRecord.
 */
class ListNode {
    FineRecord data;
    ListNode next;

    public ListNode(FineRecord data) {
        this.data = data;
        this.next = null;
    }
}

/**
 * Custom Singly Linked List for managing traffic fine records.
 * Implements basic operations: Insert (Beginning, End, Position), Delete, Traverse, Search.
 */
class TrafficFineLinkedList {
    private ListNode head;
    private int count;

    public TrafficFineLinkedList() {
        this.head = null;
        this.count = 0;
    }

    public int getCount() {
        return count;
    }

    // ------------------------------------------------------------------------
    // 3. BASIC LINKED LIST OPERATIONS
    // ------------------------------------------------------------------------

    /**
     * Operation 3.1: Insert at the beginning of the list. O(1)
     */
    public void insertAtBeginning(FineRecord record) {
        ListNode newNode = new ListNode(record);
        newNode.next = head;
        head = newNode;
        count++;
        System.out.println(">> [Success] Fine ID " + record.fineId + " inserted at beginning.");
    }

    /**
     * Operation 3.2: Insert at the end of the list. O(n)
     */
    public void insertAtEnd(FineRecord record) {
        ListNode newNode = new ListNode(record);
        if (head == null) {
            head = newNode;
        } else {
            ListNode current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        count++;
        System.out.println(">> [Success] Fine ID " + record.fineId + " inserted at end.");
    }

    /**
     * Operation 3.3: Insert at a specific 1-based position.
     */
    public boolean insertAtPosition(int position, FineRecord record) {
        if (position < 1 || position > count + 1) {
            System.out.println(">> [Error] Invalid position! Must be between 1 and " + (count + 1));
            return false;
        }
        if (position == 1) {
            insertAtBeginning(record);
            return true;
        }
        ListNode newNode = new ListNode(record);
        ListNode current = head;
        for (int i = 1; i < position - 1; i++) {
            current = current.next;
        }
        newNode.next = current.next;
        current.next = newNode;
        count++;
        System.out.println(">> [Success] Fine ID " + record.fineId + " inserted at position " + position + ".");
        return true;
    }

    /**
     * Operation 3.4: Delete from beginning. O(1)
     */
    public FineRecord deleteFromBeginning() {
        if (head == null) {
            System.out.println(">> [Error] List is empty. Nothing to delete.");
            return null;
        }
        FineRecord removed = head.data;
        head = head.next;
        count--;
        System.out.println(">> [Success] Deleted record with Fine ID " + removed.fineId + " from beginning.");
        return removed;
    }

    /**
     * Operation 3.5: Delete from end. O(n)
     */
    public FineRecord deleteFromEnd() {
        if (head == null) {
            System.out.println(">> [Error] List is empty. Nothing to delete.");
            return null;
        }
        if (head.next == null) {
            FineRecord removed = head.data;
            head = null;
            count--;
            System.out.println(">> [Success] Deleted record with Fine ID " + removed.fineId + " from end.");
            return removed;
        }
        ListNode current = head;
        while (current.next.next != null) {
            current = current.next;
        }
        FineRecord removed = current.next.data;
        current.next = null;
        count--;
        System.out.println(">> [Success] Deleted record with Fine ID " + removed.fineId + " from end.");
        return removed;
    }

    /**
     * Operation 3.6: Delete by Fine ID.
     */
    public FineRecord deleteByFineId(int fineId) {
        if (head == null) {
            System.out.println(">> [Error] List is empty. Nothing to delete.");
            return null;
        }

        // If head holds the record
        if (head.data.fineId == fineId) {
            FineRecord removed = head.data;
            head = head.next;
            count--;
            System.out.println(">> [Success] Fine ID " + fineId + " deleted successfully.");
            return removed;
        }

        ListNode current = head;
        while (current.next != null && current.next.data.fineId != fineId) {
            current = current.next;
        }

        if (current.next == null) {
            System.out.println(">> [Error] Fine ID " + fineId + " not found in the list.");
            return null;
        }

        FineRecord removed = current.next.data;
        current.next = current.next.next;
        count--;
        System.out.println(">> [Success] Fine ID " + fineId + " deleted successfully.");
        return removed;
    }

    /**
     * Operation 3.7: Search by Fine ID.
     */
    public FineRecord searchByFineId(int fineId) {
        ListNode current = head;
        while (current != null) {
            if (current.data.fineId == fineId) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Operation 3.8: Search by Vehicle Number.
     */
    public void searchByVehicleNumber(String vehicleNumber) {
        ListNode current = head;
        boolean found = false;
        printTableHeader();
        while (current != null) {
            if (current.data.vehicleNumber.equalsIgnoreCase(vehicleNumber.trim())) {
                System.out.println(current.data);
                found = true;
            }
            current = current.next;
        }
        printTableFooter();
        if (!found) {
            System.out.println(">> No fines found for vehicle number: " + vehicleNumber);
        }
    }

    /**
     * Operation 3.9: Traverse and display all records.
     */
    public void traverseAndDisplay() {
        if (head == null) {
            System.out.println(">> The traffic fine list is empty.");
            return;
        }
        printTableHeader();
        ListNode current = head;
        while (current != null) {
            System.out.println(current.data);
            current = current.next;
        }
        printTableFooter();
        System.out.println(">> Total Active Records: " + count);
    }

    private void printTableHeader() {
        System.out.println("+--------+-----------------+------------------+------------------+------------+------------+-----------+");
        System.out.println("| FineID | Vehicle No.     | Driver Name      | Violation Type   | Amount ($) | Date       | Status    |");
        System.out.println("+--------+-----------------+------------------+------------------+------------+------------+-----------+");
    }

    private void printTableFooter() {
        System.out.println("+--------+-----------------+------------------+------------------+------------+------------+-----------+");
    }
}


// ============================================================================
// 4. STACK AND QUEUE IMPLEMENTATION USING LINKED LIST
// ============================================================================

/**
 * 4.1 Stack Node
 */
class StackNode {
    FineRecord data;
    StackNode next;

    public StackNode(FineRecord data) {
        this.data = data;
        this.next = null;
    }
}

/**
 * Stack Implementation using Linked List (LIFO).
 * Real-world Use Case: Undo / Rollback Stack.
 * Stores recently added fines so the officer can undo/rollback accidental entries.
 */
class TrafficFineStack {
    private StackNode top;
    private int size;

    public TrafficFineStack() {
        this.top = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return size;
    }

    // Push: Insert at top O(1)
    public void push(FineRecord record) {
        StackNode newNode = new StackNode(new FineRecord(record));
        newNode.next = top;
        top = newNode;
        size++;
    }

    // Pop: Remove from top O(1)
    public FineRecord pop() {
        if (isEmpty()) {
            System.out.println(">> [Stack Underflow] No actions available to undo.");
            return null;
        }
        FineRecord item = top.data;
        top = top.next;
        size--;
        return item;
    }

    // Peek: Inspect top item without removing O(1)
    public FineRecord peek() {
        if (isEmpty()) {
            return null;
        }
        return top.data;
    }

    // Display all items in stack
    public void display() {
        if (isEmpty()) {
            System.out.println(">> [Undo Stack] Empty. No recent additions.");
            return;
        }
        System.out.println("--- Action History / Undo Stack (Top to Bottom) ---");
        StackNode current = top;
        int index = 1;
        while (current != null) {
            System.out.printf("[%d] Fine ID: %d | Vehicle: %s | Amount: $%.2f\n",
                    index++, current.data.fineId, current.data.vehicleNumber, current.data.fineAmount);
            current = current.next;
        }
    }
}

/**
 * 4.2 Queue Node
 */
class QueueNode {
    DisputeAppeal data;
    QueueNode next;

    public QueueNode(DisputeAppeal data) {
        this.data = data;
        this.next = null;
    }
}

/**
 * Queue Implementation using Linked List (FIFO).
 * Real-world Use Case: Citizen Fine Dispute & Appeal Processing Queue.
 * Appeals are queued in arrival order (FIFO) and processed by the traffic officer.
 */
class TrafficDisputeQueue {
    private QueueNode front;
    private QueueNode rear;
    private int size;

    public TrafficDisputeQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int getSize() {
        return size;
    }

    // Enqueue: Add to rear O(1)
    public void enqueue(DisputeAppeal appeal) {
        QueueNode newNode = new QueueNode(appeal);
        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
        System.out.println(">> [Queued] Dispute Appeal #" + appeal.appealId + " registered successfully.");
    }

    // Dequeue: Remove from front O(1)
    public DisputeAppeal dequeue() {
        if (isEmpty()) {
            System.out.println(">> [Queue Underflow] No pending disputes to process.");
            return null;
        }
        DisputeAppeal appeal = front.data;
        front = front.next;
        if (front == null) {
            rear = null; // List became empty
        }
        size--;
        return appeal;
    }

    // Peek: Inspect front appeal O(1)
    public DisputeAppeal peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    // Display all items in queue
    public void display() {
        if (isEmpty()) {
            System.out.println(">> [Dispute Queue] No pending appeals in queue.");
            return;
        }
        System.out.println("--- Pending Citizen Dispute Appeals (Front to Rear - FIFO) ---");
        QueueNode current = front;
        int pos = 1;
        while (current != null) {
            System.out.printf("[%d] %s\n", pos++, current.data.toString());
            current = current.next;
        }
    }
}


// ============================================================================
// 5. STACK APPLICATION: SIMPLE EXPRESSION HANDLING
// ============================================================================

/**
 * Generic Character Stack using Linked List for Infix/Parentheses handling.
 */
class CharStack {
    private static class CharNode {
        char data;
        CharNode next;
        CharNode(char data) { this.data = data; }
    }
    private CharNode top;

    public boolean isEmpty() { return top == null; }

    public void push(char c) {
        CharNode node = new CharNode(c);
        node.next = top;
        top = node;
    }

    public char pop() {
        if (isEmpty()) return '\0';
        char c = top.data;
        top = top.next;
        return c;
    }

    public char peek() {
        if (isEmpty()) return '\0';
        return top.data;
    }
}

/**
 * Generic Double/Numeric Stack using Linked List for Postfix evaluation.
 */
class DoubleStack {
    private static class DoubleNode {
        double data;
        DoubleNode next;
        DoubleNode(double data) { this.data = data; }
    }
    private DoubleNode top;

    public boolean isEmpty() { return top == null; }

    public void push(double val) {
        DoubleNode node = new DoubleNode(val);
        node.next = top;
        top = node;
    }

    public double pop() {
        if (isEmpty()) throw new IllegalStateException("Stack Underflow");
        double val = top.data;
        top = top.next;
        return val;
    }

    public double peek() {
        if (isEmpty()) throw new IllegalStateException("Stack Underflow");
        return top.data;
    }
}

/**
 * Expression Handler applying Stack algorithms:
 * 1. Balanced Parentheses verification
 * 2. Infix to Postfix conversion
 * 3. Postfix expression evaluation for Dynamic Fine / Penalty formula calculation
 *    (e.g., base_fine + late_fee * multiplier - discount)
 */
class FineExpressionHandler {

    /**
     * 5.1 Balanced Parentheses / Delimiter Checker using Stack
     */
    public static boolean isBalanced(String expr) {
        CharStack stack = new CharStack();
        for (int i = 0; i < expr.length(); i++) {
            char ch = expr.charAt(i);
            if (ch == '(' || ch == '{' || ch == '[') {
                stack.push(ch);
            } else if (ch == ')' || ch == '}' || ch == ']') {
                if (stack.isEmpty()) return false;
                char open = stack.pop();
                if ((ch == ')' && open != '(') ||
                    (ch == '}' && open != '{') ||
                    (ch == ']' && open != '[')) {
                    return false;
                }
            }
        }
        return stack.isEmpty();
    }

    private static int precedence(char op) {
        switch (op) {
            case '+':
            case '-':
                return 1;
            case '*':
            case '/':
                return 2;
            case '^':
                return 3;
            default:
                return -1;
        }
    }

    /**
     * 5.2 Infix to Postfix Conversion using Stack.
     * Tokens are separated by space for clear multi-digit handling.
     */
    public static String infixToPostfix(String infix) {
        if (!isBalanced(infix)) {
            throw new IllegalArgumentException("Expression has unbalanced parentheses!");
        }

        StringBuilder postfix = new StringBuilder();
        CharStack stack = new CharStack();
        int n = infix.length();

        for (int i = 0; i < n; i++) {
            char c = infix.charAt(i);

            // Ignore whitespace
            if (Character.isWhitespace(c)) continue;

            // If operand (digit or decimal point), read full number
            if (Character.isDigit(c) || c == '.') {
                StringBuilder number = new StringBuilder();
                while (i < n && (Character.isDigit(infix.charAt(i)) || infix.charAt(i) == '.')) {
                    number.append(infix.charAt(i));
                    i++;
                }
                i--; // step back one char
                postfix.append(number.toString()).append(" ");
            } else if (c == '(') {
                stack.push(c);
            } else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    postfix.append(stack.pop()).append(" ");
                }
                stack.pop(); // Remove '('
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^') {
                while (!stack.isEmpty() && precedence(stack.peek()) >= precedence(c)) {
                    postfix.append(stack.pop()).append(" ");
                }
                stack.push(c);
            }
        }

        while (!stack.isEmpty()) {
            postfix.append(stack.pop()).append(" ");
        }

        return postfix.toString().trim();
    }

    /**
     * 5.3 Postfix Expression Evaluation using Stack.
     */
    public static double evaluatePostfix(String postfix) {
        DoubleStack stack = new DoubleStack();
        String[] tokens = postfix.split("\\s+");

        for (String token : tokens) {
            if (token.isEmpty()) continue;

            // Check if operator
            if (token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/")) {
                if (stack.isEmpty()) throw new IllegalArgumentException("Invalid postfix expression.");
                double b = stack.pop();
                if (stack.isEmpty()) throw new IllegalArgumentException("Invalid postfix expression.");
                double a = stack.pop();

                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/":
                        if (b == 0) throw new ArithmeticException("Division by zero in formula!");
                        stack.push(a / b);
                        break;
                }
            } else {
                // Must be an operand number
                try {
                    double val = Double.parseDouble(token);
                    stack.push(val);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Unknown token in expression: " + token);
                }
            }
        }

        double result = stack.pop();
        if (!stack.isEmpty()) {
            throw new IllegalArgumentException("Invalid postfix expression (extra operands).");
        }
        return result;
    }
}


// ============================================================================
// MAIN APPLICATION (CLI INTERACTIVE DEMONSTRATION & PRACTICAL TESTING)
// ============================================================================

public class TrafficFineSystem {
    private static TrafficFineLinkedList fineList = new TrafficFineLinkedList();
    private static TrafficFineStack undoStack = new TrafficFineStack();
    private static TrafficDisputeQueue disputeQueue = new TrafficDisputeQueue();
    private static int nextFineId = 1005;
    private static int nextAppealId = 501;

    public static void main(String[] args) {
        // Pre-populate realistic dataset (Requirement 1)
        loadSampleData();

        Scanner sc = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            printMenu();
            System.out.print("Enter choice [0-12]: ");
            if (!sc.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                sc.next();
                continue;
            }
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1: // Traverse & Display all records
                    fineList.traverseAndDisplay();
                    break;

                case 2: // Insert at End
                    addNewFine(sc, 1);
                    break;

                case 3: // Insert at Beginning
                    addNewFine(sc, 2);
                    break;

                case 4: // Insert at Specific Position
                    addNewFine(sc, 3);
                    break;

                case 5: // Delete by Fine ID
                    System.out.print("Enter Fine ID to delete: ");
                    int idToDelete = sc.nextInt();
                    sc.nextLine();
                    fineList.deleteByFineId(idToDelete);
                    break;

                case 6: // Search by Vehicle Number
                    System.out.print("Enter Vehicle Number (e.g. KA-05-NB-4421): ");
                    String vNo = sc.nextLine();
                    fineList.searchByVehicleNumber(vNo);
                    break;

                case 7: // Search by Fine ID
                    System.out.print("Enter Fine ID: ");
                    int searchId = sc.nextInt();
                    sc.nextLine();
                    FineRecord rec = fineList.searchByFineId(searchId);
                    if (rec != null) {
                        System.out.println(">> Record Found:\n" + rec);
                    } else {
                        System.out.println(">> Record with Fine ID " + searchId + " not found.");
                    }
                    break;

                case 8: // Undo Last Added Fine (Stack Operation)
                    undoLastFine();
                    break;

                case 9: // View Undo Stack
                    undoStack.display();
                    break;

                case 10: // Register Citizen Dispute Appeal (Queue Enqueue)
                    registerDispute(sc);
                    break;

                case 11: // Process Next Dispute Appeal (Queue Dequeue)
                    processDispute();
                    break;

                case 12: // Dynamic Fine Expression Evaluator (Stack Application)
                    handleExpressionMenu(sc);
                    break;

                case 0:
                    System.out.println("\nExiting Traffic Fine Management System. Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice! Please select an option between 0 and 12.");
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("=================================================================");
        System.out.println("         TRAFFIC FINE MANAGEMENT SYSTEM (DSA PHASE 1)");
        System.out.println("=================================================================");
        System.out.println(" [LINKED LIST - BASIC OPERATIONS]");
        System.out.println("  1. Traverse & Display All Fine Records");
        System.out.println("  2. Insert Fine at End");
        System.out.println("  3. Insert Fine at Beginning");
        System.out.println("  4. Insert Fine at Specific Position");
        System.out.println("  5. Delete Fine Record by Fine ID");
        System.out.println("  6. Search Fines by Vehicle Number");
        System.out.println("  7. Search Fine by Fine ID");
        System.out.println(" [STACK OPERATIONS - UNDO LOG]");
        System.out.println("  8. Undo Last Added Fine (Stack Pop & List Rollback)");
        System.out.println("  9. View Undo History Stack (Top to Bottom)");
        System.out.println(" [QUEUE OPERATIONS - CITIZEN DISPUTES]");
        System.out.println(" 10. Register Citizen Dispute Appeal (Queue Enqueue)");
        System.out.println(" 11. Process Next Dispute in Line (Queue Dequeue - FIFO)");
        System.out.println(" [STACK APPLICATION - EXPRESSION HANDLING]");
        System.out.println(" 12. Evaluate Dynamic Fine / Penalty Formula using Stack");
        System.out.println("  0. Exit System");
        System.out.println("=================================================================");
    }

    private static void addNewFine(Scanner sc, int mode) {
        System.out.println("\n--- Enter New Fine Details ---");
        int fid = nextFineId++;
        System.out.println("Generated Fine ID: " + fid);

        System.out.print("Enter Vehicle Number (e.g. DL-01-AB-1234): ");
        String vNum = sc.nextLine().trim();

        System.out.print("Enter Driver Name: ");
        String driver = sc.nextLine().trim();

        System.out.println("Select Violation Type:");
        System.out.println(" 1. Speeding ($1000)");
        System.out.println(" 2. Red Light Jump ($500)");
        System.out.println(" 3. No Helmet ($500)");
        System.out.println(" 4. Drunk Driving ($10000)");
        System.out.println(" 5. Custom / Other");
        System.out.print("Choice: ");
        int vChoice = sc.nextInt();
        sc.nextLine();

        String violation;
        double amount;
        switch (vChoice) {
            case 1: violation = "Speeding"; amount = 1000.0; break;
            case 2: violation = "Red Light Jump"; amount = 500.0; break;
            case 3: violation = "No Helmet"; amount = 500.0; break;
            case 4: violation = "Drunk Driving"; amount = 10000.0; break;
            default:
                System.out.print("Enter Custom Violation Name: ");
                violation = sc.nextLine().trim();
                System.out.print("Enter Fine Amount ($): ");
                amount = sc.nextDouble();
                sc.nextLine();
        }

        System.out.print("Enter Date (YYYY-MM-DD) [or press Enter for today]: ");
        String date = sc.nextLine().trim();
        if (date.isEmpty()) date = "2026-10-07";

        FineRecord record = new FineRecord(fid, vNum, driver, violation, amount, date, "UNPAID");

        if (mode == 1) {
            fineList.insertAtEnd(record);
        } else if (mode == 2) {
            fineList.insertAtBeginning(record);
        } else if (mode == 3) {
            System.out.print("Enter position (1 to " + (fineList.getCount() + 1) + "): ");
            int pos = sc.nextInt();
            sc.nextLine();
            fineList.insertAtPosition(pos, record);
        }

        // Push to undo stack so the operation can be rolled back
        undoStack.push(record);
    }

    private static void undoLastFine() {
        if (undoStack.isEmpty()) {
            System.out.println(">> [Undo Failed] No recent additions to undo.");
            return;
        }
        FineRecord lastRecord = undoStack.pop();
        System.out.println(">> Rolling back addition of Fine ID: " + lastRecord.fineId + " (" + lastRecord.vehicleNumber + ")");
        fineList.deleteByFineId(lastRecord.fineId);
        System.out.println(">> [Undo Complete] Record unlinked from Linked List.");
    }

    private static void registerDispute(Scanner sc) {
        System.out.println("\n--- Citizen Fine Dispute Registration ---");
        System.out.print("Enter Fine ID to contest: ");
        int fid = sc.nextInt();
        sc.nextLine();

        FineRecord record = fineList.searchByFineId(fid);
        if (record == null) {
            System.out.println(">> [Error] Fine ID " + fid + " does not exist in the system!");
            return;
        }

        System.out.print("Enter Citizen / Applicant Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Reason for Dispute (e.g., False camera reading): ");
        String reason = sc.nextLine().trim();

        DisputeAppeal appeal = new DisputeAppeal(nextAppealId++, fid, name, reason);
        disputeQueue.enqueue(appeal);
        record.status = "CONTESTED";
    }

    private static void processDispute() {
        System.out.println("\n--- Processing Citizen Dispute (FIFO) ---");
        if (disputeQueue.isEmpty()) {
            System.out.println(">> No pending dispute appeals in queue.");
            return;
        }
        DisputeAppeal appeal = disputeQueue.dequeue();
        System.out.println(">> Now reviewing: " + appeal);
        FineRecord record = fineList.searchByFineId(appeal.fineId);
        if (record != null) {
            System.out.println(">> Associated Fine Details: " + record);
            record.status = "REVIEWED";
            System.out.println(">> Fine ID " + record.fineId + " status updated to REVIEWED.");
        }
    }

    private static void handleExpressionMenu(Scanner sc) {
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("    STACK APPLICATION: DYNAMIC PENALTY FORMULA EVALUATOR");
        System.out.println("-------------------------------------------------------------");
        System.out.println("Traffic departments often calculate dynamic fines with surcharges:");
        System.out.println("Example: ( 1000 + 200 ) * 2 - 100");
        System.out.println("Where: (BaseFine + Surcharge) * RepeatMultiplier - Discount");
        System.out.println();
        System.out.print("Enter formula expression: ");
        String expr = sc.nextLine().trim();

        System.out.println("\n[Step 1: Parentheses Validation using CharStack]");
        boolean balanced = FineExpressionHandler.isBalanced(expr);
        System.out.println(">> Balanced Parentheses: " + (balanced ? "YES (Valid syntax)" : "NO (Syntax Error)"));
        if (!balanced) {
            System.out.println(">> Error: Please check brackets matching in your formula!");
            return;
        }

        try {
            System.out.println("\n[Step 2: Infix to Postfix Conversion using Stack]");
            String postfix = FineExpressionHandler.infixToPostfix(expr);
            System.out.println(">> Infix Expression  : " + expr);
            System.out.println(">> Postfix Notation  : " + postfix);

            System.out.println("\n[Step 3: Postfix Evaluation using DoubleStack]");
            double result = FineExpressionHandler.evaluatePostfix(postfix);
            System.out.printf(">> Evaluated Total Payable Fine: $%.2f\n", result);
        } catch (Exception e) {
            System.out.println(">> Evaluation Error: " + e.getMessage());
        }
    }

    private static void loadSampleData() {
        // Pre-loaded realistic sample data for immediate practical demonstration
        fineList.insertAtEnd(new FineRecord(1001, "KA-05-NB-4421", "Aarav Sharma", "Speeding", 1000.0, "2026-10-01", "UNPAID"));
        fineList.insertAtEnd(new FineRecord(1002, "MH-12-DE-9988", "Priya Patel", "Red Light Jump", 500.0, "2026-10-02", "PAID"));
        fineList.insertAtEnd(new FineRecord(1003, "DL-01-AB-1234", "Rohan Verma", "Drunk Driving", 10000.0, "2026-10-03", "UNPAID"));
        fineList.insertAtEnd(new FineRecord(1004, "TN-07-JK-5566", "Ananya Reddy", "No Helmet", 500.0, "2026-10-04", "CONTESTED"));

        // Pre-load a sample dispute in queue
        disputeQueue.enqueue(new DisputeAppeal(500, 1004, "Ananya Reddy", "Was pillion rider wearing helmet; camera misread."));
    }
}
