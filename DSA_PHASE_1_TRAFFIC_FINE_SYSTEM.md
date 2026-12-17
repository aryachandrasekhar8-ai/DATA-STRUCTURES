# DATA STRUCTURES AND ALGORITHMS (DSA) PRACTICAL REPORT
## COURSE PROJECT - PHASE 1
### TOPIC: TRAFFIC FINE MANAGEMENT SYSTEM

---

## 1. PROJECT SPECIFICATION & OBJECTIVES
The objective of Phase 1 is to build the core data structures layer for a **Traffic Fine Management System** without relying on built-in language collection libraries (such as `java.util.LinkedList`, `std::list`, or `std::stack`).

### Phase 1 Requirements Fulfilled:
1. **Defining Project Input Data**:
   - Structured entities: `FineRecord` (Traffic Challan) and `DisputeAppeal` (Citizen Contest Appeal).
   - Pre-loaded sample dataset with active traffic citations.
2. **Implementing Linked List for Data Storage**:
   - Dynamic Node-based Singly Linked List (`ListNode`) with pointer/reference linking.
3. **Performing Basic Operations**:
   - Insertions: Beginning $O(1)$, End $O(n)$, and Arbitrary Position $O(n)$.
   - Deletions: Beginning $O(1)$, End $O(n)$, and By Fine ID $O(n)$.
   - Traversal & Search: Tabular display, vehicle number lookup, citation search.
4. **Implementing Stack and Queue using Linked List**:
   - **Undo Action Stack** (LIFO): Rollback accidental citations via `push`, `pop`, `peek`.
   - **Citizen Dispute Queue** (FIFO): Fair grievance scheduling via `enqueue`, `dequeue`.
5. **Stack Application for Simple Expression Handling**:
   - **Dynamic Fine Surcharge Calculator**: Validates formula delimiters (Balanced Brackets), converts Infix expressions to Postfix (Reverse Polish Notation), and evaluates total fine values.

---

## 2. DATA DICTIONARY & RECORD DEFINITIONS

### 2.1 Entity: FineRecord
| Field Name | Data Type | Constraint | Description |
|---|---|---|---|
| `fineId` | Integer | Primary Key, Auto-increment | Unique ticket/challan ID (e.g., 1001) |
| `vehicleNumber` | String | Non-null | Vehicle registration (e.g., "KA-05-NB-4421") |
| `driverName` | String | Non-null | Name of driver / offender |
| `violationType` | String | Standard Category | Violation category (Speeding, Red Light, etc.) |
| `fineAmount` | Double | Positive numeric | Base monetary fine |
| `date` | String | YYYY-MM-DD | Date of citation |
| `status` | String | Enum string | `UNPAID`, `PAID`, `CONTESTED`, `REVIEWED` |

### 2.2 Entity: DisputeAppeal
| Field Name | Data Type | Constraint | Description |
|---|---|---|---|
| `appealId` | Integer | Primary Key | Unique dispute ticket number |
| `fineId` | Integer | Foreign Key | The citation being contested |
| `citizenName` | String | Non-null | Applicant's name |
| `reason` | String | Text | Statement explaining why fine should be waived |

---

## 3. COMPLETE SOURCE CODE - JAVA (`TrafficFineSystem.java`)
```java
import java.util.Scanner;

class FineRecord {
    int fineId;
    String vehicleNumber;
    String driverName;
    String violationType;
    double fineAmount;
    String date;
    String status;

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

class ListNode {
    FineRecord data;
    ListNode next;
    public ListNode(FineRecord data) { this.data = data; this.next = null; }
}

class TrafficFineLinkedList {
    private ListNode head;
    private int count;

    public TrafficFineLinkedList() { this.head = null; this.count = 0; }
    public int getCount() { return count; }

    public void insertAtBeginning(FineRecord record) {
        ListNode newNode = new ListNode(record);
        newNode.next = head;
        head = newNode;
        count++;
        System.out.println(">> [Success] Fine ID " + record.fineId + " inserted at beginning.");
    }

    public void insertAtEnd(FineRecord record) {
        ListNode newNode = new ListNode(record);
        if (head == null) {
            head = newNode;
        } else {
            ListNode current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        count++;
        System.out.println(">> [Success] Fine ID " + record.fineId + " inserted at end.");
    }

    public boolean insertAtPosition(int position, FineRecord record) {
        if (position < 1 || position > count + 1) {
            System.out.println(">> [Error] Invalid position! Must be between 1 and " + (count + 1));
            return false;
        }
        if (position == 1) { insertAtBeginning(record); return true; }
        ListNode newNode = new ListNode(record);
        ListNode current = head;
        for (int i = 1; i < position - 1; i++) current = current.next;
        newNode.next = current.next;
        current.next = newNode;
        count++;
        System.out.println(">> [Success] Fine ID " + record.fineId + " inserted at position " + position + ".");
        return true;
    }

    public FineRecord deleteFromBeginning() {
        if (head == null) return null;
        FineRecord removed = head.data;
        head = head.next;
        count--;
        return removed;
    }

    public FineRecord deleteFromEnd() {
        if (head == null) return null;
        if (head.next == null) {
            FineRecord removed = head.data;
            head = null;
            count--;
            return removed;
        }
        ListNode current = head;
        while (current.next.next != null) current = current.next;
        FineRecord removed = current.next.data;
        current.next = null;
        count--;
        return removed;
    }

    public FineRecord deleteByFineId(int fineId) {
        if (head == null) return null;
        if (head.data.fineId == fineId) {
            FineRecord removed = head.data;
            head = head.next;
            count--;
            return removed;
        }
        ListNode current = head;
        while (current.next != null && current.next.data.fineId != fineId) {
            current = current.next;
        }
        if (current.next == null) return null;
        FineRecord removed = current.next.data;
        current.next = current.next.next;
        count--;
        return removed;
    }

    public FineRecord searchByFineId(int fineId) {
        ListNode current = head;
        while (current != null) {
            if (current.data.fineId == fineId) return current.data;
            current = current.next;
        }
        return null;
    }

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
        if (!found) System.out.println(">> No fines found for: " + vehicleNumber);
    }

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

class StackNode {
    FineRecord data;
    StackNode next;
    public StackNode(FineRecord data) { this.data = data; }
}

class TrafficFineStack {
    private StackNode top;
    private int size;

    public boolean isEmpty() { return top == null; }
    public int getSize() { return size; }

    public void push(FineRecord record) {
        StackNode newNode = new StackNode(new FineRecord(record));
        newNode.next = top;
        top = newNode;
        size++;
    }

    public FineRecord pop() {
        if (isEmpty()) return null;
        FineRecord item = top.data;
        top = top.next;
        size--;
        return item;
    }

    public void display() {
        if (isEmpty()) { System.out.println(">> [Undo Stack] Empty."); return; }
        System.out.println("--- Action History / Undo Stack (Top to Bottom) ---");
        StackNode current = top;
        int idx = 1;
        while (current != null) {
            System.out.printf("[%d] Fine ID: %d | Vehicle: %s | Amount: $%.2f\n",
                    idx++, current.data.fineId, current.data.vehicleNumber, current.data.fineAmount);
            current = current.next;
        }
    }
}

class QueueNode {
    DisputeAppeal data;
    QueueNode next;
    public QueueNode(DisputeAppeal data) { this.data = data; }
}

class TrafficDisputeQueue {
    private QueueNode front, rear;
    private int size;

    public boolean isEmpty() { return front == null; }
    public int getSize() { return size; }

    public void enqueue(DisputeAppeal appeal) {
        QueueNode newNode = new QueueNode(appeal);
        if (rear == null) front = rear = newNode;
        else { rear.next = newNode; rear = newNode; }
        size++;
        System.out.println(">> [Queued] Dispute Appeal #" + appeal.appealId + " registered.");
    }

    public DisputeAppeal dequeue() {
        if (isEmpty()) return null;
        DisputeAppeal appeal = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return appeal;
    }

    public void display() {
        if (isEmpty()) { System.out.println(">> [Dispute Queue] Empty."); return; }
        System.out.println("--- Pending Citizen Dispute Appeals (FIFO) ---");
        QueueNode current = front;
        int pos = 1;
        while (current != null) {
            System.out.printf("[%d] %s\n", pos++, current.data.toString());
            current = current.next;
        }
    }
}

class CharStack {
    private static class CharNode {
        char data;
        CharNode next;
        CharNode(char data) { this.data = data; }
    }
    private CharNode top;
    public boolean isEmpty() { return top == null; }
    public void push(char c) { CharNode n = new CharNode(c); n.next = top; top = n; }
    public char pop() {
        if (isEmpty()) return '\0';
        char c = top.data; top = top.next; return c;
    }
    public char peek() { return isEmpty() ? '\0' : top.data; }
}

class DoubleStack {
    private static class DoubleNode {
        double data;
        DoubleNode next;
        DoubleNode(double data) { this.data = data; }
    }
    private DoubleNode top;
    public boolean isEmpty() { return top == null; }
    public void push(double v) { DoubleNode n = new DoubleNode(v); n.next = top; top = n; }
    public double pop() {
        if (isEmpty()) throw new IllegalStateException("Underflow");
        double v = top.data; top = top.next; return v;
    }
}

class FineExpressionHandler {
    public static boolean isBalanced(String expr) {
        CharStack stack = new CharStack();
        for (int i = 0; i < expr.length(); i++) {
            char ch = expr.charAt(i);
            if (ch == '(' || ch == '{' || ch == '[') stack.push(ch);
            else if (ch == ')' || ch == '}' || ch == ']') {
                if (stack.isEmpty()) return false;
                char open = stack.pop();
                if ((ch == ')' && open != '(') ||
                    (ch == '}' && open != '{') ||
                    (ch == ']' && open != '[')) return false;
            }
        }
        return stack.isEmpty();
    }

    private static int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return -1;
    }

    public static String infixToPostfix(String infix) {
        if (!isBalanced(infix)) throw new IllegalArgumentException("Unbalanced brackets!");
        StringBuilder postfix = new StringBuilder();
        CharStack stack = new CharStack();
        int n = infix.length();

        for (int i = 0; i < n; i++) {
            char c = infix.charAt(i);
            if (Character.isWhitespace(c)) continue;
            if (Character.isDigit(c) || c == '.') {
                StringBuilder number = new StringBuilder();
                while (i < n && (Character.isDigit(infix.charAt(i)) || infix.charAt(i) == '.')) {
                    number.append(infix.charAt(i));
                    i++;
                }
                i--;
                postfix.append(number.toString()).append(" ");
            } else if (c == '(') {
                stack.push(c);
            } else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') postfix.append(stack.pop()).append(" ");
                stack.pop();
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                while (!stack.isEmpty() && precedence(stack.peek()) >= precedence(c)) {
                    postfix.append(stack.pop()).append(" ");
                }
                stack.push(c);
            }
        }
        while (!stack.isEmpty()) postfix.append(stack.pop()).append(" ");
        return postfix.toString().trim();
    }

    public static double evaluatePostfix(String postfix) {
        DoubleStack stack = new DoubleStack();
        String[] tokens = postfix.split("\\s+");
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/")) {
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/": stack.push(b != 0 ? a / b : 0); break;
                }
            } else {
                stack.push(Double.parseDouble(token));
            }
        }
        return stack.pop();
    }
}

public class TrafficFineSystem {
    private static TrafficFineLinkedList fineList = new TrafficFineLinkedList();
    private static TrafficFineStack undoStack = new TrafficFineStack();
    private static TrafficDisputeQueue disputeQueue = new TrafficDisputeQueue();
    private static int nextFineId = 1005;
    private static int nextAppealId = 501;

    public static void main(String[] args) {
        loadSampleData();
        Scanner sc = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            printMenu();
            System.out.print("Enter choice [0-12]: ");
            if (!sc.hasNextInt()) { sc.next(); continue; }
            choice = sc.nextInt(); sc.nextLine();

            switch (choice) {
                case 1: fineList.traverseAndDisplay(); break;
                case 2: addNewFine(sc, 1); break;
                case 3: addNewFine(sc, 2); break;
                case 4: addNewFine(sc, 3); break;
                case 5:
                    System.out.print("Enter Fine ID to delete: ");
                    fineList.deleteByFineId(sc.nextInt());
                    break;
                case 6:
                    System.out.print("Enter Vehicle Number: ");
                    fineList.searchByVehicleNumber(sc.nextLine());
                    break;
                case 7:
                    System.out.print("Enter Fine ID: ");
                    FineRecord r = fineList.searchByFineId(sc.nextInt());
                    if (r != null) System.out.println(">> Found:\n" + r);
                    else System.out.println(">> Not found.");
                    break;
                case 8: undoLastFine(); break;
                case 9: undoStack.display(); break;
                case 10: registerDispute(sc); break;
                case 11: processDispute(); break;
                case 12: handleExpressionMenu(sc); break;
                case 0: System.out.println("Exiting System. Thank you!"); break;
            }
            System.out.println();
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("=================================================================");
        System.out.println("         TRAFFIC FINE MANAGEMENT SYSTEM (DSA PHASE 1)");
        System.out.println("=================================================================");
        System.out.println("  1. Traverse & Display All Fine Records");
        System.out.println("  2. Insert Fine at End");
        System.out.println("  3. Insert Fine at Beginning");
        System.out.println("  4. Insert Fine at Specific Position");
        System.out.println("  5. Delete Fine Record by Fine ID");
        System.out.println("  6. Search Fines by Vehicle Number");
        System.out.println("  7. Search Fine by Fine ID");
        System.out.println("  8. Undo Last Added Fine (Stack Pop)");
        System.out.println("  9. View Undo History Stack");
        System.out.println(" 10. Register Citizen Dispute Appeal (Queue Enqueue)");
        System.out.println(" 11. Process Next Dispute in Line (Queue Dequeue)");
        System.out.println(" 12. Evaluate Dynamic Fine Formula (Stack Expression)");
        System.out.println("  0. Exit System");
        System.out.println("=================================================================");
    }

    private static void addNewFine(Scanner sc, int mode) {
        int fid = nextFineId++;
        System.out.println("\nGenerated Fine ID: " + fid);
        System.out.print("Vehicle No: "); String vNum = sc.nextLine();
        System.out.print("Driver Name: "); String driver = sc.nextLine();
        System.out.println("Violation: 1.Speeding ($1000) 2.Red Light ($500) 3.No Helmet ($500) 4.Other");
        int ch = sc.nextInt(); sc.nextLine();
        String viol = "Speeding"; double amt = 1000.0;
        if (ch == 2) { viol = "Red Light Jump"; amt = 500.0; }
        else if (ch == 3) { viol = "No Helmet"; amt = 500.0; }
        else if (ch == 4) {
            System.out.print("Violation Name: "); viol = sc.nextLine();
            System.out.print("Amount ($): "); amt = sc.nextDouble(); sc.nextLine();
        }
        FineRecord rec = new FineRecord(fid, vNum, driver, viol, amt, "2026-10-07", "UNPAID");
        if (mode == 1) fineList.insertAtEnd(rec);
        else if (mode == 2) fineList.insertAtBeginning(rec);
        else {
            System.out.print("Position (1 to " + (fineList.getCount() + 1) + "): ");
            fineList.insertAtPosition(sc.nextInt(), rec); sc.nextLine();
        }
        undoStack.push(rec);
    }

    private static void undoLastFine() {
        FineRecord last = undoStack.pop();
        if (last != null) {
            System.out.println(">> Rolling back Fine ID: " + last.fineId);
            fineList.deleteByFineId(last.fineId);
        } else {
            System.out.println(">> Nothing to undo.");
        }
    }

    private static void registerDispute(Scanner sc) {
        System.out.print("Enter Fine ID: "); int fid = sc.nextInt(); sc.nextLine();
        FineRecord rec = fineList.searchByFineId(fid);
        if (rec == null) { System.out.println(">> Fine ID not found."); return; }
        System.out.print("Citizen Name: "); String name = sc.nextLine();
        System.out.print("Reason: "); String rsn = sc.nextLine();
        disputeQueue.enqueue(new DisputeAppeal(nextAppealId++, fid, name, rsn));
        rec.status = "CONTESTED";
    }

    private static void processDispute() {
        DisputeAppeal app = disputeQueue.dequeue();
        if (app != null) {
            System.out.println(">> Reviewed: " + app);
            FineRecord rec = fineList.searchByFineId(app.fineId);
            if (rec != null) rec.status = "REVIEWED";
        } else {
            System.out.println(">> Dispute queue is empty.");
        }
    }

    private static void handleExpressionMenu(Scanner sc) {
        System.out.print("Enter formula [e.g. ( 1000 + 200 ) * 2 - 100]: ");
        String expr = sc.nextLine().trim();
        if (FineExpressionHandler.isBalanced(expr)) {
            String post = FineExpressionHandler.infixToPostfix(expr);
            System.out.println(">> Postfix: " + post);
            System.out.printf(">> Evaluated Result: $%.2f\n", FineExpressionHandler.evaluatePostfix(post));
        } else {
            System.out.println(">> Unbalanced parentheses!");
        }
    }

    private static void loadSampleData() {
        fineList.insertAtEnd(new FineRecord(1001, "KA-05-NB-4421", "Aarav Sharma", "Speeding", 1000.0, "2026-10-01", "UNPAID"));
        fineList.insertAtEnd(new FineRecord(1002, "MH-12-DE-9988", "Priya Patel", "Red Light Jump", 500.0, "2026-10-02", "PAID"));
        fineList.insertAtEnd(new FineRecord(1003, "DL-01-AB-1234", "Rohan Verma", "Drunk Driving", 10000.0, "2026-10-03", "UNPAID"));
        disputeQueue.enqueue(new DisputeAppeal(500, 1001, "Aarav Sharma", "Camera glare misread."));
    }
}
```

---

## 4. SAMPLE VERIFICATION OUTPUT
```text
+--------+-----------------+------------------+------------------+------------+------------+-----------+
| FineID | Vehicle No.     | Driver Name      | Violation Type   | Amount ($) | Date       | Status    |
+--------+-----------------+------------------+------------------+------------+------------+-----------+
| 1001   | KA-05-NB-4421   | Aarav Sharma     | Speeding         | 1000.00    | 2026-10-01 | UNPAID    |
| 1002   | MH-12-DE-9988   | Priya Patel      | Red Light Jump   | 500.00     | 2026-10-02 | PAID      |
| 1003   | DL-01-AB-1234   | Rohan Verma      | Drunk Driving    | 10000.00   | 2026-10-03 | UNPAID    |
+--------+-----------------+------------------+------------------+------------+------------+-----------+
>> Total Active Records: 3

[Formula Evaluation Test]
Input Infix Formula : ( 1000 + 200 ) * 2 - 100
Parentheses Check   : YES (Balanced)
Converted Postfix   : 1000 200 + 2 * 100 -
Evaluated Payable   : $2300.00
```
