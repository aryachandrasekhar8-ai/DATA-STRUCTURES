/**
 * ============================================================================
 * DATA STRUCTURES & ALGORITHMS PRACTICAL - PHASE 1
 * PROJECT TOPIC: TRAFFIC FINE MANAGEMENT SYSTEM (C++ VERSION)
 * ============================================================================
 * 
 * Requirements Covered:
 * 1. Defining project input data (Records & Elements)
 * 2. Implementing custom Singly Linked List for record storage (No STL list)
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

#include <iostream>
#include <string>
#include <sstream>
#include <iomanip>
#include <cmath>
#include <cctype>

using namespace std;

// ============================================================================
// 1. PROJECT INPUT DATA (DATA STRUCTURES & RECORD DEFINITIONS)
// ============================================================================

/**
 * FineRecord: Represents an individual traffic violation fine.
 */
struct FineRecord {
    int fineId;              // Unique fine ticket ID (e.g., 1001)
    string vehicleNumber;    // Vehicle registration number (e.g., "KA-05-NB-4421")
    string driverName;       // Name of violator/driver
    string violationType;    // Speeding, Red Light, No Helmet, Drunk Driving
    double fineAmount;       // Fine amount in currency units
    string date;             // Date of violation (YYYY-MM-DD)
    string status;           // UNPAID, PAID, CONTESTED, REVIEWED

    FineRecord() : fineId(0), fineAmount(0.0) {}

    FineRecord(int id, string vNum, string dName, string vType, double amount, string dt, string st)
        : fineId(id), vehicleNumber(vNum), driverName(dName), violationType(vType),
          fineAmount(amount), date(dt), status(st) {}

    void displayRow() const {
        cout << "| " << setw(6) << left << fineId
             << " | " << setw(15) << left << vehicleNumber
             << " | " << setw(16) << left << driverName
             << " | " << setw(16) << left << violationType
             << " | " << setw(10) << fixed << setprecision(2) << right << fineAmount
             << " | " << setw(10) << left << ("  " + date)
             << " | " << setw(9)  << left << status << " |" << endl;
    }
};

/**
 * DisputeAppeal: Record used in the Queue for handling citizen disputes/appeals.
 */
struct DisputeAppeal {
    int appealId;
    int fineId;
    string citizenName;
    string reason;

    DisputeAppeal() : appealId(0), fineId(0) {}

    DisputeAppeal(int aId, int fId, string name, string rsn)
        : appealId(aId), fineId(fId), citizenName(name), reason(rsn) {}

    void display() const {
        cout << "[Appeal #" << appealId << "] Fine ID: " << fineId 
             << " | Citizen: " << citizenName << " | Reason: " << reason << endl;
    }
};


// ============================================================================
// 2. LINKED LIST NODE AND IMPLEMENTATION FOR DATA STORAGE
// ============================================================================

/**
 * Node for the Singly Linked List holding FineRecord.
 */
struct ListNode {
    FineRecord data;
    ListNode* next;

    ListNode(const FineRecord& rec) : data(rec), next(nullptr) {}
};

/**
 * Custom Singly Linked List for managing traffic fine records.
 * Implements basic operations: Insert (Beginning, End, Position), Delete, Traverse, Search.
 */
class TrafficFineLinkedList {
private:
    ListNode* head;
    int count;

    void printTableHeader() const {
        cout << "+--------+-----------------+------------------+------------------+------------+------------+-----------+" << endl;
        cout << "| FineID | Vehicle No.     | Driver Name      | Violation Type   | Amount ($) | Date       | Status    |" << endl;
        cout << "+--------+-----------------+------------------+------------------+------------+------------+-----------+" << endl;
    }

    void printTableFooter() const {
        cout << "+--------+-----------------+------------------+------------------+------------+------------+-----------+" << endl;
    }

public:
    TrafficFineLinkedList() : head(nullptr), count(0) {}

    ~TrafficFineLinkedList() {
        ListNode* current = head;
        while (current != nullptr) {
            ListNode* nextNode = current->next;
            delete current;
            current = nextNode;
        }
    }

    int getCount() const { return count; }

    // ------------------------------------------------------------------------
    // 3. BASIC LINKED LIST OPERATIONS
    // ------------------------------------------------------------------------

    // Operation 3.1: Insert at beginning. O(1)
    void insertAtBeginning(const FineRecord& record) {
        ListNode* newNode = new ListNode(record);
        newNode->next = head;
        head = newNode;
        count++;
        cout << ">> [Success] Fine ID " << record.fineId << " inserted at beginning." << endl;
    }

    // Operation 3.2: Insert at end. O(n)
    void insertAtEnd(const FineRecord& record) {
        ListNode* newNode = new ListNode(record);
        if (head == nullptr) {
            head = newNode;
        } else {
            ListNode* current = head;
            while (current->next != nullptr) {
                current = current->next;
            }
            current->next = newNode;
        }
        count++;
        cout << ">> [Success] Fine ID " << record.fineId << " inserted at end." << endl;
    }

    // Operation 3.3: Insert at specific position (1-based).
    bool insertAtPosition(int position, const FineRecord& record) {
        if (position < 1 || position > count + 1) {
            cout << ">> [Error] Invalid position! Must be between 1 and " << (count + 1) << endl;
            return false;
        }
        if (position == 1) {
            insertAtBeginning(record);
            return true;
        }
        ListNode* newNode = new ListNode(record);
        ListNode* current = head;
        for (int i = 1; i < position - 1; i++) {
            current = current->next;
        }
        newNode->next = current->next;
        current->next = newNode;
        count++;
        cout << ">> [Success] Fine ID " << record.fineId << " inserted at position " << position << "." << endl;
        return true;
    }

    // Operation 3.4: Delete from beginning. O(1)
    bool deleteFromBeginning(FineRecord& outRecord) {
        if (head == nullptr) {
            cout << ">> [Error] List is empty. Nothing to delete." << endl;
            return false;
        }
        ListNode* temp = head;
        outRecord = temp->data;
        head = head->next;
        delete temp;
        count--;
        cout << ">> [Success] Deleted record with Fine ID " << outRecord.fineId << " from beginning." << endl;
        return true;
    }

    // Operation 3.5: Delete from end. O(n)
    bool deleteFromEnd(FineRecord& outRecord) {
        if (head == nullptr) {
            cout << ">> [Error] List is empty. Nothing to delete." << endl;
            return false;
        }
        if (head->next == nullptr) {
            outRecord = head->data;
            delete head;
            head = nullptr;
            count--;
            cout << ">> [Success] Deleted record with Fine ID " << outRecord.fineId << " from end." << endl;
            return true;
        }
        ListNode* current = head;
        while (current->next->next != nullptr) {
            current = current->next;
        }
        outRecord = current->next->data;
        delete current->next;
        current->next = nullptr;
        count--;
        cout << ">> [Success] Deleted record with Fine ID " << outRecord.fineId << " from end." << endl;
        return true;
    }

    // Operation 3.6: Delete by Fine ID.
    bool deleteByFineId(int fineId, FineRecord& outRecord) {
        if (head == nullptr) {
            cout << ">> [Error] List is empty. Nothing to delete." << endl;
            return false;
        }
        if (head->data.fineId == fineId) {
            ListNode* temp = head;
            outRecord = temp->data;
            head = head->next;
            delete temp;
            count--;
            cout << ">> [Success] Fine ID " << fineId << " deleted successfully." << endl;
            return true;
        }
        ListNode* current = head;
        while (current->next != nullptr && current->next->data.fineId != fineId) {
            current = current->next;
        }
        if (current->next == nullptr) {
            cout << ">> [Error] Fine ID " << fineId << " not found in the list." << endl;
            return false;
        }
        ListNode* temp = current->next;
        outRecord = temp->data;
        current->next = temp->next;
        delete temp;
        count--;
        cout << ">> [Success] Fine ID " << fineId << " deleted successfully." << endl;
        return true;
    }

    // Operation 3.7: Search by Fine ID.
    FineRecord* searchByFineId(int fineId) {
        ListNode* current = head;
        while (current != nullptr) {
            if (current->data.fineId == fineId) {
                return &(current->data);
            }
            current = current->next;
        }
        return nullptr;
    }

    // Operation 3.8: Search by Vehicle Number.
    void searchByVehicleNumber(const string& vehicleNumber) const {
        ListNode* current = head;
        bool found = false;
        printTableHeader();
        while (current != nullptr) {
            if (current->data.vehicleNumber == vehicleNumber) {
                current->data.displayRow();
                found = true;
            }
            current = current->next;
        }
        printTableFooter();
        if (!found) {
            cout << ">> No fines found for vehicle number: " << vehicleNumber << endl;
        }
    }

    // Operation 3.9: Traverse and display all records.
    void traverseAndDisplay() const {
        if (head == nullptr) {
            cout << ">> The traffic fine list is empty." << endl;
            return;
        }
        printTableHeader();
        ListNode* current = head;
        while (current != nullptr) {
            current->data.displayRow();
            current = current->next;
        }
        printTableFooter();
        cout << ">> Total Active Records: " << count << endl;
    }
};


// ============================================================================
// 4. STACK AND QUEUE IMPLEMENTATION USING LINKED LIST
// ============================================================================

/**
 * 4.1 Stack Node
 */
struct StackNode {
    FineRecord data;
    StackNode* next;

    StackNode(const FineRecord& rec) : data(rec), next(nullptr) {}
};

/**
 * Stack Implementation using Linked List (LIFO).
 * Real-world Use Case: Undo / Rollback Stack.
 */
class TrafficFineStack {
private:
    StackNode* top;
    int size;

public:
    TrafficFineStack() : top(nullptr), size(0) {}

    ~TrafficFineStack() {
        while (!isEmpty()) {
            pop();
        }
    }

    bool isEmpty() const { return top == nullptr; }
    int getSize() const { return size; }

    // Push: Insert at top O(1)
    void push(const FineRecord& record) {
        StackNode* newNode = new StackNode(record);
        newNode->next = top;
        top = newNode;
        size++;
    }

    // Pop: Remove from top O(1)
    bool pop(FineRecord& outRecord) {
        if (isEmpty()) {
            cout << ">> [Stack Underflow] No actions available to undo." << endl;
            return false;
        }
        StackNode* temp = top;
        outRecord = temp->data;
        top = top->next;
        delete temp;
        size--;
        return true;
    }

    void pop() {
        FineRecord dummy;
        pop(dummy);
    }

    // Display stack items
    void display() const {
        if (isEmpty()) {
            cout << ">> [Undo Stack] Empty. No recent additions." << endl;
            return;
        }
        cout << "--- Action History / Undo Stack (Top to Bottom) ---" << endl;
        StackNode* current = top;
        int idx = 1;
        while (current != nullptr) {
            cout << "[" << idx++ << "] Fine ID: " << current->data.fineId
                 << " | Vehicle: " << current->data.vehicleNumber
                 << " | Amount: $" << fixed << setprecision(2) << current->data.fineAmount << endl;
            current = current->next;
        }
    }
};

/**
 * 4.2 Queue Node
 */
struct QueueNode {
    DisputeAppeal data;
    QueueNode* next;

    QueueNode(const DisputeAppeal& app) : data(app), next(nullptr) {}
};

/**
 * Queue Implementation using Linked List (FIFO).
 * Real-world Use Case: Citizen Fine Dispute & Appeal Processing Queue.
 */
class TrafficDisputeQueue {
private:
    QueueNode* front;
    QueueNode* rear;
    int size;

public:
    TrafficDisputeQueue() : front(nullptr), rear(nullptr), size(0) {}

    ~TrafficDisputeQueue() {
        while (!isEmpty()) {
            dequeue();
        }
    }

    bool isEmpty() const { return front == nullptr; }
    int getSize() const { return size; }

    // Enqueue: Add to rear O(1)
    void enqueue(const DisputeAppeal& appeal) {
        QueueNode* newNode = new QueueNode(appeal);
        if (rear == nullptr) {
            front = rear = newNode;
        } else {
            rear->next = newNode;
            rear = newNode;
        }
        size++;
        cout << ">> [Queued] Dispute Appeal #" << appeal.appealId << " registered successfully." << endl;
    }

    // Dequeue: Remove from front O(1)
    bool dequeue(DisputeAppeal& outAppeal) {
        if (isEmpty()) {
            cout << ">> [Queue Underflow] No pending disputes to process." << endl;
            return false;
        }
        QueueNode* temp = front;
        outAppeal = temp->data;
        front = front->next;
        if (front == nullptr) {
            rear = nullptr;
        }
        delete temp;
        size--;
        return true;
    }

    void dequeue() {
        DisputeAppeal dummy;
        dequeue(dummy);
    }

    // Display queue
    void display() const {
        if (isEmpty()) {
            cout << ">> [Dispute Queue] No pending appeals in queue." << endl;
            return;
        }
        cout << "--- Pending Citizen Dispute Appeals (Front to Rear - FIFO) ---" << endl;
        QueueNode* current = front;
        int pos = 1;
        while (current != nullptr) {
            cout << "[" << pos++ << "] ";
            current->data.display();
            current = current->next;
        }
    }
};


// ============================================================================
// 5. STACK APPLICATION: SIMPLE EXPRESSION HANDLING
// ============================================================================

/**
 * Generic Char Stack using Linked List
 */
class CharStack {
private:
    struct CharNode {
        char data;
        CharNode* next;
        CharNode(char c) : data(c), next(nullptr) {}
    };
    CharNode* top;

public:
    CharStack() : top(nullptr) {}
    ~CharStack() {
        while (!isEmpty()) pop();
    }
    bool isEmpty() const { return top == nullptr; }
    void push(char c) {
        CharNode* node = new CharNode(c);
        node->next = top;
        top = node;
    }
    char pop() {
        if (isEmpty()) return '\0';
        CharNode* temp = top;
        char c = temp->data;
        top = top->next;
        delete temp;
        return c;
    }
    char peek() const {
        if (isEmpty()) return '\0';
        return top->data;
    }
};

/**
 * Generic Double Stack using Linked List
 */
class DoubleStack {
private:
    struct DoubleNode {
        double data;
        DoubleNode* next;
        DoubleNode(double v) : data(v), next(nullptr) {}
    };
    DoubleNode* top;

public:
    DoubleStack() : top(nullptr) {}
    ~DoubleStack() {
        while (!isEmpty()) pop();
    }
    bool isEmpty() const { return top == nullptr; }
    void push(double val) {
        DoubleNode* node = new DoubleNode(val);
        node->next = top;
        top = node;
    }
    double pop() {
        if (isEmpty()) return 0.0;
        DoubleNode* temp = top;
        double val = temp->data;
        top = top->next;
        delete temp;
        return val;
    }
    double peek() const {
        if (isEmpty()) return 0.0;
        return top->data;
    }
};

/**
 * Expression Handler applying Stack algorithms:
 * 1. Balanced Parentheses verification
 * 2. Infix to Postfix conversion
 * 3. Postfix expression evaluation for Dynamic Fine / Penalty formula calculation
 */
class FineExpressionHandler {
private:
    static int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        if (op == '^') return 3;
        return -1;
    }

public:
    // 5.1 Balanced Parentheses / Delimiter Checker
    static bool isBalanced(const string& expr) {
        CharStack stack;
        for (char ch : expr) {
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

    // 5.2 Infix to Postfix Conversion
    static string infixToPostfix(const string& infix) {
        if (!isBalanced(infix)) {
            return "ERROR: Unbalanced Parentheses";
        }
        string postfix = "";
        CharStack stack;
        int n = infix.length();

        for (int i = 0; i < n; i++) {
            char c = infix[i];
            if (isspace(c)) continue;

            if (isdigit(c) || c == '.') {
                string number = "";
                while (i < n && (isdigit(infix[i]) || infix[i] == '.')) {
                    number += infix[i];
                    i++;
                }
                i--;
                postfix += number + " ";
            } else if (c == '(') {
                stack.push(c);
            } else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    postfix += stack.pop();
                    postfix += " ";
                }
                stack.pop(); // Remove '('
            } else if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^') {
                while (!stack.isEmpty() && precedence(stack.peek()) >= precedence(c)) {
                    postfix += stack.pop();
                    postfix += " ";
                }
                stack.push(c);
            }
        }
        while (!stack.isEmpty()) {
            postfix += stack.pop();
            postfix += " ";
        }
        return postfix;
    }

    // 5.3 Postfix Expression Evaluation
    static double evaluatePostfix(const string& postfix) {
        DoubleStack stack;
        stringstream ss(postfix);
        string token;

        while (ss >> token) {
            if (token == "+" || token == "-" || token == "*" || token == "/") {
                double b = stack.pop();
                double a = stack.pop();
                if (token == "+") stack.push(a + b);
                else if (token == "-") stack.push(a - b);
                else if (token == "*") stack.push(a * b);
                else if (token == "/") {
                    if (b == 0) {
                        cout << ">> [Math Error] Division by zero!" << endl;
                        return 0.0;
                    }
                    stack.push(a / b);
                }
            } else {
                stack.push(stod(token));
            }
        }
        return stack.pop();
    }
};


// ============================================================================
// MAIN APPLICATION (CLI INTERACTIVE DEMONSTRATION & PRACTICAL TESTING)
// ============================================================================

TrafficFineLinkedList fineList;
TrafficFineStack undoStack;
TrafficDisputeQueue disputeQueue;
int nextFineId = 1005;
int nextAppealId = 501;

void loadSampleData() {
    fineList.insertAtEnd(FineRecord(1001, "KA-05-NB-4421", "Aarav Sharma", "Speeding", 1000.0, "2026-10-01", "UNPAID"));
    fineList.insertAtEnd(FineRecord(1002, "MH-12-DE-9988", "Priya Patel", "Red Light Jump", 500.0, "2026-10-02", "PAID"));
    fineList.insertAtEnd(FineRecord(1003, "DL-01-AB-1234", "Rohan Verma", "Drunk Driving", 10000.0, "2026-10-03", "UNPAID"));
    fineList.insertAtEnd(FineRecord(1004, "TN-07-JK-5566", "Ananya Reddy", "No Helmet", 500.0, "2026-10-04", "CONTESTED"));

    disputeQueue.enqueue(DisputeAppeal(500, 1004, "Ananya Reddy", "Was pillion rider wearing helmet; camera misread."));
}

void printMenu() {
    cout << "=================================================================" << endl;
    cout << "         TRAFFIC FINE MANAGEMENT SYSTEM (DSA PHASE 1 - C++)" << endl;
    cout << "=================================================================" << endl;
    cout << " [LINKED LIST - BASIC OPERATIONS]" << endl;
    cout << "  1. Traverse & Display All Fine Records" << endl;
    cout << "  2. Insert Fine at End" << endl;
    cout << "  3. Insert Fine at Beginning" << endl;
    cout << "  4. Insert Fine at Specific Position" << endl;
    cout << "  5. Delete Fine Record by Fine ID" << endl;
    cout << "  6. Search Fines by Vehicle Number" << endl;
    cout << "  7. Search Fine by Fine ID" << endl;
    cout << " [STACK OPERATIONS - UNDO LOG]" << endl;
    cout << "  8. Undo Last Added Fine (Stack Pop & List Rollback)" << endl;
    cout << "  9. View Undo History Stack (Top to Bottom)" << endl;
    cout << " [QUEUE OPERATIONS - CITIZEN DISPUTES]" << endl;
    cout << " 10. Register Citizen Dispute Appeal (Queue Enqueue)" << endl;
    cout << " 11. Process Next Dispute in Line (Queue Dequeue - FIFO)" << endl;
    cout << " [STACK APPLICATION - EXPRESSION HANDLING]" << endl;
    cout << " 12. Evaluate Dynamic Fine / Penalty Formula using Stack" << endl;
    cout << "  0. Exit System" << endl;
    cout << "=================================================================" << endl;
}

void addNewFine(int mode) {
    cout << "\n--- Enter New Fine Details ---" << endl;
    int fid = nextFineId++;
    cout << "Generated Fine ID: " << fid << endl;

    cout << "Enter Vehicle Number (e.g. DL-01-AB-1234): ";
    string vNum;
    getline(cin, vNum);

    cout << "Enter Driver Name: ";
    string driver;
    getline(cin, driver);

    cout << "Select Violation Type:" << endl;
    cout << " 1. Speeding ($1000)" << endl;
    cout << " 2. Red Light Jump ($500)" << endl;
    cout << " 3. No Helmet ($500)" << endl;
    cout << " 4. Drunk Driving ($10000)" << endl;
    cout << " 5. Custom / Other" << endl;
    cout << "Choice: ";
    int vChoice;
    cin >> vChoice;
    cin.ignore();

    string violation;
    double amount = 0.0;
    switch (vChoice) {
        case 1: violation = "Speeding"; amount = 1000.0; break;
        case 2: violation = "Red Light Jump"; amount = 500.0; break;
        case 3: violation = "No Helmet"; amount = 500.0; break;
        case 4: violation = "Drunk Driving"; amount = 10000.0; break;
        default:
            cout << "Enter Custom Violation Name: ";
            getline(cin, violation);
            cout << "Enter Fine Amount ($): ";
            cin >> amount;
            cin.ignore();
    }

    cout << "Enter Date (YYYY-MM-DD) [or press Enter for today]: ";
    string date;
    getline(cin, date);
    if (date.empty()) date = "2026-10-07";

    FineRecord record(fid, vNum, driver, violation, amount, date, "UNPAID");

    if (mode == 1) {
        fineList.insertAtEnd(record);
    } else if (mode == 2) {
        fineList.insertAtBeginning(record);
    } else if (mode == 3) {
        cout << "Enter position (1 to " << (fineList.getCount() + 1) << "): ";
        int pos;
        cin >> pos;
        cin.ignore();
        fineList.insertAtPosition(pos, record);
    }

    // Push to undo stack
    undoStack.push(record);
}

void undoLastFine() {
    FineRecord lastRecord;
    if (undoStack.pop(lastRecord)) {
        cout << ">> Rolling back addition of Fine ID: " << lastRecord.fineId << " (" << lastRecord.vehicleNumber << ")" << endl;
        FineRecord removed;
        fineList.deleteByFineId(lastRecord.fineId, removed);
        cout << ">> [Undo Complete] Record unlinked from Linked List." << endl;
    }
}

void registerDispute() {
    cout << "\n--- Citizen Fine Dispute Registration ---" << endl;
    cout << "Enter Fine ID to contest: ";
    int fid;
    cin >> fid;
    cin.ignore();

    FineRecord* record = fineList.searchByFineId(fid);
    if (record == nullptr) {
        cout << ">> [Error] Fine ID " << fid << " does not exist in the system!" << endl;
        return;
    }

    cout << "Enter Citizen / Applicant Name: ";
    string name;
    getline(cin, name);

    cout << "Enter Reason for Dispute: ";
    string reason;
    getline(cin, reason);

    DisputeAppeal appeal(nextAppealId++, fid, name, reason);
    disputeQueue.enqueue(appeal);
    record->status = "CONTESTED";
}

void processDispute() {
    cout << "\n--- Processing Citizen Dispute (FIFO) ---" << endl;
    DisputeAppeal appeal;
    if (disputeQueue.dequeue(appeal)) {
        cout << ">> Now reviewing: ";
        appeal.display();
        FineRecord* record = fineList.searchByFineId(appeal.fineId);
        if (record != nullptr) {
            cout << ">> Associated Fine Details: " << endl;
            record->displayRow();
            record->status = "REVIEWED";
            cout << ">> Fine ID " << record->fineId << " status updated to REVIEWED." << endl;
        }
    }
}

void handleExpressionMenu() {
    cout << "\n-------------------------------------------------------------" << endl;
    cout << "    STACK APPLICATION: DYNAMIC PENALTY FORMULA EVALUATOR" << endl;
    cout << "-------------------------------------------------------------" << endl;
    cout << "Traffic departments calculate dynamic fines with surcharges:" << endl;
    cout << "Example: ( 1000 + 200 ) * 2 - 100" << endl;
    cout << "Where: (BaseFine + Surcharge) * RepeatMultiplier - Discount" << endl << endl;

    cout << "Enter formula expression: ";
    string expr;
    getline(cin, expr);

    cout << "\n[Step 1: Parentheses Validation using CharStack]" << endl;
    bool balanced = FineExpressionHandler::isBalanced(expr);
    cout << ">> Balanced Parentheses: " << (balanced ? "YES (Valid syntax)" : "NO (Syntax Error)") << endl;
    if (!balanced) {
        cout << ">> Error: Please check brackets matching in your formula!" << endl;
        return;
    }

    cout << "\n[Step 2: Infix to Postfix Conversion using Stack]" << endl;
    string postfix = FineExpressionHandler::infixToPostfix(expr);
    cout << ">> Infix Expression  : " << expr << endl;
    cout << ">> Postfix Notation  : " << postfix << endl;

    cout << "\n[Step 3: Postfix Evaluation using DoubleStack]" << endl;
    double result = FineExpressionHandler::evaluatePostfix(postfix);
    cout << ">> Evaluated Total Payable Fine: $" << fixed << setprecision(2) << result << endl;
}

int main() {
    loadSampleData();
    int choice = -1;

    while (choice != 0) {
        printMenu();
        cout << "Enter choice [0-12]: ";
        if (!(cin >> choice)) {
            cout << "Invalid input! Please enter a number." << endl;
            cin.clear();
            string discard;
            getline(cin, discard);
            continue;
        }
        cin.ignore();

        switch (choice) {
            case 1: fineList.traverseAndDisplay(); break;
            case 2: addNewFine(1); break;
            case 3: addNewFine(2); break;
            case 4: addNewFine(3); break;
            case 5: {
                cout << "Enter Fine ID to delete: ";
                int id; cin >> id; cin.ignore();
                FineRecord removed;
                fineList.deleteByFineId(id, removed);
                break;
            }
            case 6: {
                cout << "Enter Vehicle Number (e.g. KA-05-NB-4421): ";
                string vNo; getline(cin, vNo);
                fineList.searchByVehicleNumber(vNo);
                break;
            }
            case 7: {
                cout << "Enter Fine ID: ";
                int sid; cin >> sid; cin.ignore();
                FineRecord* rec = fineList.searchByFineId(sid);
                if (rec != nullptr) {
                    cout << ">> Record Found:" << endl;
                    rec->displayRow();
                } else {
                    cout << ">> Record with Fine ID " << sid << " not found." << endl;
                }
                break;
            }
            case 8: undoLastFine(); break;
            case 9: undoStack.display(); break;
            case 10: registerDispute(); break;
            case 11: processDispute(); break;
            case 12: handleExpressionMenu(); break;
            case 0:
                cout << "\nExiting Traffic Fine Management System. Thank you!" << endl;
                break;
            default:
                cout << "Invalid choice! Please select an option between 0 and 12." << endl;
        }
        cout << endl;
    }
    return 0;
}
