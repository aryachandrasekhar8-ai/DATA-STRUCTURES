"""
============================================================================
DATA STRUCTURES & ALGORITHMS PRACTICAL - PHASE 1
PROJECT TOPIC: TRAFFIC FINE MANAGEMENT SYSTEM (PYTHON VERSION)
============================================================================

Requirements Covered:
1. Defining project input data (Records & Elements)
2. Implementing custom Singly Linked List for record storage (No Python list/deque)
3. Performing basic Linked List operations (Insert, Delete, Traverse, Search)
4. Implementing custom Stack and Queue using Linked List:
     - Stack: Undo / Action Rollback mechanism
     - Queue: Citizen Dispute / Appeal processing FIFO line
5. Applying Stack for Expression Handling:
     - Balanced Parentheses checking
     - Infix to Postfix conversion
     - Postfix expression evaluation for dynamic penalty formulas
============================================================================
"""

# ============================================================================
# 1. PROJECT INPUT DATA (DATA STRUCTURES & RECORD DEFINITIONS)
# ============================================================================

class FineRecord:
    def __init__(self, fine_id, vehicle_number, driver_name, violation_type, fine_amount, date, status):
        self.fine_id = fine_id              # Unique fine ticket ID (e.g. 1001)
        self.vehicle_number = vehicle_number  # Vehicle registration number
        self.driver_name = driver_name      # Name of driver
        self.violation_type = violation_type  # Speeding, Red Light, etc.
        self.fine_amount = float(fine_amount) # Amount in dollars
        self.date = date                    # YYYY-MM-DD
        self.status = status                # UNPAID, PAID, CONTESTED, REVIEWED

    def __str__(self):
        return (f"| {self.fine_id:<6} | {self.vehicle_number:<15} | {self.driver_name:<16} "
                f"| {self.violation_type:<16} | {self.fine_amount:>10.2f} | {self.date:<10} | {self.status:<9} |")


class DisputeAppeal:
    def __init__(self, appeal_id, fine_id, citizen_name, reason):
        self.appeal_id = appeal_id
        self.fine_id = fine_id
        self.citizen_name = citizen_name
        self.reason = reason

    def __str__(self):
        return f"[Appeal #{self.appeal_id}] Fine ID: {self.fine_id} | Citizen: {self.citizen_name} | Reason: {self.reason}"


# ============================================================================
# 2. LINKED LIST NODE AND IMPLEMENTATION FOR DATA STORAGE
# ============================================================================

class ListNode:
    def __init__(self, data):
        self.data = data
        self.next = None


class TrafficFineLinkedList:
    def __init__(self):
        self.head = None
        self.count = 0

    def print_header(self):
        print("+--------+-----------------+------------------+------------------+------------+------------+-----------+")
        print("| FineID | Vehicle No.     | Driver Name      | Violation Type   | Amount ($) | Date       | Status    |")
        print("+--------+-----------------+------------------+------------------+------------+------------+-----------+")

    def print_footer(self):
        print("+--------+-----------------+------------------+------------------+------------+------------+-----------+")

    # 3.1 Insert at beginning: O(1)
    def insert_at_beginning(self, record):
        new_node = ListNode(record)
        new_node.next = self.head
        self.head = new_node
        self.count += 1
        print(f">> [Success] Fine ID {record.fine_id} inserted at beginning.")

    # 3.2 Insert at end: O(n)
    def insert_at_end(self, record):
        new_node = ListNode(record)
        if not self.head:
            self.head = new_node
        else:
            curr = self.head
            while curr.next:
                curr = curr.next
            curr.next = new_node
        self.count += 1
        print(f">> [Success] Fine ID {record.fine_id} inserted at end.")

    # 3.3 Insert at specific position (1-based)
    def insert_at_position(self, position, record):
        if position < 1 or position > self.count + 1:
            print(f">> [Error] Invalid position! Must be between 1 and {self.count + 1}")
            return False
        if position == 1:
            self.insert_at_beginning(record)
            return True
        new_node = ListNode(record)
        curr = self.head
        for _ in range(position - 2):
            curr = curr.next
        new_node.next = curr.next
        curr.next = new_node
        self.count += 1
        print(f">> [Success] Fine ID {record.fine_id} inserted at position {position}.")
        return True

    # 3.4 Delete from beginning: O(1)
    def delete_from_beginning(self):
        if not self.head:
            print(">> [Error] List is empty. Nothing to delete.")
            return None
        removed = self.head.data
        self.head = self.head.next
        self.count -= 1
        print(f">> [Success] Deleted record with Fine ID {removed.fine_id} from beginning.")
        return removed

    # 3.5 Delete from end: O(n)
    def delete_from_end(self):
        if not self.head:
            print(">> [Error] List is empty. Nothing to delete.")
            return None
        if not self.head.next:
            removed = self.head.data
            self.head = None
            self.count -= 1
            print(f">> [Success] Deleted record with Fine ID {removed.fine_id} from end.")
            return removed
        curr = self.head
        while curr.next.next:
            curr = curr.next
        removed = curr.next.data
        curr.next = None
        self.count -= 1
        print(f">> [Success] Deleted record with Fine ID {removed.fine_id} from end.")
        return removed

    # 3.6 Delete by Fine ID
    def delete_by_fine_id(self, fine_id):
        if not self.head:
            print(">> [Error] List is empty. Nothing to delete.")
            return None
        if self.head.data.fine_id == fine_id:
            removed = self.head.data
            self.head = self.head.next
            self.count -= 1
            print(f">> [Success] Fine ID {fine_id} deleted successfully.")
            return removed
        curr = self.head
        while curr.next and curr.next.data.fine_id != fine_id:
            curr = curr.next
        if not curr.next:
            print(f">> [Error] Fine ID {fine_id} not found in the list.")
            return None
        removed = curr.next.data
        curr.next = curr.next.next
        self.count -= 1
        print(f">> [Success] Fine ID {fine_id} deleted successfully.")
        return removed

    # 3.7 Search by Fine ID
    def search_by_fine_id(self, fine_id):
        curr = self.head
        while curr:
            if curr.data.fine_id == fine_id:
                return curr.data
            curr = curr.next
        return None

    # 3.8 Search by Vehicle Number
    def search_by_vehicle_number(self, vehicle_number):
        curr = self.head
        found = False
        self.print_header()
        while curr:
            if curr.data.vehicle_number.strip().upper() == vehicle_number.strip().upper():
                print(curr.data)
                found = True
            curr = curr.next
        self.print_footer()
        if not found:
            print(f">> No fines found for vehicle number: {vehicle_number}")

    # 3.9 Traverse & Display all records
    def traverse_and_display(self):
        if not self.head:
            print(">> The traffic fine list is empty.")
            return
        self.print_header()
        curr = self.head
        while curr:
            print(curr.data)
            curr = curr.next
        self.print_footer()
        print(f">> Total Active Records: {self.count}")


# ============================================================================
# 4. STACK AND QUEUE IMPLEMENTATION USING LINKED LIST
# ============================================================================

class StackNode:
    def __init__(self, data):
        self.data = data
        self.next = None


class TrafficFineStack:
    """Stack Implementation using Linked List (LIFO) for Undo Rollback."""
    def __init__(self):
        self.top = None
        self.size = 0

    def is_empty(self):
        return self.top is None

    def push(self, record):
        node = StackNode(record)
        node.next = self.top
        self.top = node
        self.size += 1

    def pop(self):
        if self.is_empty():
            print(">> [Stack Underflow] No actions available to undo.")
            return None
        val = self.top.data
        self.top = self.top.next
        self.size -= 1
        return val

    def display(self):
        if self.is_empty():
            print(">> [Undo Stack] Empty. No recent additions.")
            return
        print("--- Action History / Undo Stack (Top to Bottom) ---")
        curr = self.top
        idx = 1
        while curr:
            print(f"[{idx}] Fine ID: {curr.data.fine_id} | Vehicle: {curr.data.vehicle_number} | Amount: ${curr.data.fine_amount:.2f}")
            curr = curr.next
            idx += 1


class QueueNode:
    def __init__(self, data):
        self.data = data
        self.next = None


class TrafficDisputeQueue:
    """Queue Implementation using Linked List (FIFO) for Citizen Appeals."""
    def __init__(self):
        self.front = None
        self.rear = None
        self.size = 0

    def is_empty(self):
        return self.front is None

    def enqueue(self, appeal):
        node = QueueNode(appeal)
        if not self.rear:
            self.front = self.rear = node
        else:
            self.rear.next = node
            self.rear = node
        self.size += 1
        print(f">> [Queued] Dispute Appeal #{appeal.appeal_id} registered successfully.")

    def dequeue(self):
        if self.is_empty():
            print(">> [Queue Underflow] No pending disputes to process.")
            return None
        val = self.front.data
        self.front = self.front.next
        if not self.front:
            self.rear = None
        self.size -= 1
        return val

    def display(self):
        if self.is_empty():
            print(">> [Dispute Queue] No pending appeals in queue.")
            return
        print("--- Pending Citizen Dispute Appeals (Front to Rear - FIFO) ---")
        curr = self.front
        idx = 1
        while curr:
            print(f"[{idx}] {curr.data}")
            curr = curr.next
            idx += 1


# ============================================================================
# 5. STACK APPLICATION: SIMPLE EXPRESSION HANDLING
# ============================================================================

class CharStack:
    class Node:
        def __init__(self, val):
            self.val = val
            self.next = None

    def __init__(self):
        self.top = None

    def is_empty(self):
        return self.top is None

    def push(self, c):
        node = self.Node(c)
        node.next = self.top
        self.top = node

    def pop(self):
        if self.is_empty(): return None
        v = self.top.val
        self.top = self.top.next
        return v

    def peek(self):
        return self.top.val if self.top else None


class FineExpressionHandler:
    @staticmethod
    def is_balanced(expr):
        stack = CharStack()
        matching = {')': '(', '}': '{', ']': '['}
        for ch in expr:
            if ch in "({[":
                stack.push(ch)
            elif ch in ")}]":
                if stack.is_empty() or stack.pop() != matching[ch]:
                    return False
        return stack.is_empty()

    @staticmethod
    def precedence(op):
        if op in ('+', '-'): return 1
        if op in ('*', '/'): return 2
        if op == '^': return 3
        return -1

    @staticmethod
    def infix_to_postfix(infix):
        if not FineExpressionHandler.is_balanced(infix):
            raise ValueError("Expression has unbalanced parentheses!")

        postfix = []
        stack = CharStack()
        i = 0
        n = len(infix)

        while i < n:
            c = infix[i]
            if c.isspace():
                i += 1
                continue

            if c.isdigit() or c == '.':
                num = []
                while i < n and (infix[i].isdigit() or infix[i] == '.'):
                    num.append(infix[i])
                    i += 1
                postfix.append("".join(num))
                continue
            elif c == '(':
                stack.push(c)
            elif c == ')':
                while not stack.is_empty() and stack.peek() != '(':
                    postfix.append(stack.pop())
                stack.pop() # remove '('
            elif c in "+-*/^":
                while (not stack.is_empty() and 
                       FineExpressionHandler.precedence(stack.peek()) >= FineExpressionHandler.precedence(c)):
                    postfix.append(stack.pop())
                stack.push(c)
            i += 1

        while not stack.is_empty():
            postfix.append(stack.pop())

        return " ".join(postfix)

    @staticmethod
    def evaluate_postfix(postfix):
        stack = []
        tokens = postfix.split()
        for t in tokens:
            if t in ("+", "-", "*", "/"):
                b = stack.pop()
                a = stack.pop()
                if t == '+': stack.append(a + b)
                elif t == '-': stack.append(a - b)
                elif t == '*': stack.append(a * b)
                elif t == '/':
                    if b == 0: raise ZeroDivisionError("Division by zero in formula!")
                    stack.append(a / b)
            else:
                stack.append(float(t))
        return stack.pop()


# ============================================================================
# MAIN APPLICATION INTERACTIVE CLI
# ============================================================================

def main():
    fine_list = TrafficFineLinkedList()
    undo_stack = TrafficFineStack()
    dispute_queue = TrafficDisputeQueue()
    next_fine_id = 1005
    next_appeal_id = 501

    # Pre-populate sample records
    fine_list.insert_at_end(FineRecord(1001, "KA-05-NB-4421", "Aarav Sharma", "Speeding", 1000.0, "2026-10-01", "UNPAID"))
    fine_list.insert_at_end(FineRecord(1002, "MH-12-DE-9988", "Priya Patel", "Red Light Jump", 500.0, "2026-10-02", "PAID"))
    fine_list.insert_at_end(FineRecord(1003, "DL-01-AB-1234", "Rohan Verma", "Drunk Driving", 10000.0, "2026-10-03", "UNPAID"))
    fine_list.insert_at_end(FineRecord(1004, "TN-07-JK-5566", "Ananya Reddy", "No Helmet", 500.0, "2026-10-04", "CONTESTED"))
    dispute_queue.enqueue(DisputeAppeal(500, 1004, "Ananya Reddy", "Was pillion rider wearing helmet; camera misread."))

    while True:
        print("\n=================================================================")
        print("         TRAFFIC FINE MANAGEMENT SYSTEM (DSA PHASE 1 - PYTHON)")
        print("=================================================================")
        print(" [LINKED LIST - BASIC OPERATIONS]")
        print("  1. Traverse & Display All Fine Records")
        print("  2. Insert Fine at End")
        print("  3. Insert Fine at Beginning")
        print("  4. Insert Fine at Specific Position")
        print("  5. Delete Fine Record by Fine ID")
        print("  6. Search Fines by Vehicle Number")
        print("  7. Search Fine by Fine ID")
        print(" [STACK OPERATIONS - UNDO LOG]")
        print("  8. Undo Last Added Fine (Stack Pop & List Rollback)")
        print("  9. View Undo History Stack (Top to Bottom)")
        print(" [QUEUE OPERATIONS - CITIZEN DISPUTES]")
        print(" 10. Register Citizen Dispute Appeal (Queue Enqueue)")
        print(" 11. Process Next Dispute in Line (Queue Dequeue - FIFO)")
        print(" [STACK APPLICATION - EXPRESSION HANDLING]")
        print(" 12. Evaluate Dynamic Fine / Penalty Formula using Stack")
        print("  0. Exit System")
        print("=================================================================")

        choice = input("Enter choice [0-12]: ").strip()
        if choice == '1':
            fine_list.traverse_and_display()
        elif choice in ('2', '3', '4'):
            fid = next_fine_id
            next_fine_id += 1
            print(f"\nGenerated Fine ID: {fid}")
            vnum = input("Enter Vehicle Number (e.g. KA-01-AA-1111): ").strip()
            name = input("Enter Driver Name: ").strip()
            print("1. Speeding ($1000) | 2. Red Light ($500) | 3. No Helmet ($500) | 4. Other")
            vc = input("Choice: ").strip()
            v_types = {'1': ("Speeding", 1000.0), '2': ("Red Light Jump", 500.0), '3': ("No Helmet", 500.0)}
            if vc in v_types:
                vtype, famount = v_types[vc]
            else:
                vtype = input("Enter Violation Name: ").strip()
                famount = float(input("Enter Fine Amount ($): ").strip())
            dt = input("Date (YYYY-MM-DD) [Default: 2026-10-07]: ").strip() or "2026-10-07"
            record = FineRecord(fid, vnum, name, vtype, famount, dt, "UNPAID")
            if choice == '2':
                fine_list.insert_at_end(record)
            elif choice == '3':
                fine_list.insert_at_beginning(record)
            else:
                pos = int(input(f"Enter position (1 to {fine_list.count + 1}): "))
                fine_list.insert_at_position(pos, record)
            undo_stack.push(record)
        elif choice == '5':
            fid = int(input("Enter Fine ID to delete: "))
            fine_list.delete_by_fine_id(fid)
        elif choice == '6':
            vnum = input("Enter Vehicle Number: ").strip()
            fine_list.search_by_vehicle_number(vnum)
        elif choice == '7':
            fid = int(input("Enter Fine ID: "))
            r = fine_list.search_by_fine_id(fid)
            if r:
                print(">> Record Found:\n", r)
            else:
                print(f">> Fine ID {fid} not found.")
        elif choice == '8':
            last = undo_stack.pop()
            if last:
                print(f">> Rolling back addition of Fine ID: {last.fine_id} ({last.vehicle_number})")
                fine_list.delete_by_fine_id(last.fine_id)
                print(">> [Undo Complete] Record unlinked from Linked List.")
        elif choice == '9':
            undo_stack.display()
        elif choice == '10':
            fid = int(input("Enter Fine ID to contest: "))
            rec = fine_list.search_by_fine_id(fid)
            if not rec:
                print(f">> Fine ID {fid} does not exist.")
            else:
                cname = input("Enter Citizen Name: ").strip()
                rsn = input("Enter Reason for Dispute: ").strip()
                dispute_queue.enqueue(DisputeAppeal(next_appeal_id, fid, cname, rsn))
                next_appeal_id += 1
                rec.status = "CONTESTED"
        elif choice == '11':
            app = dispute_queue.dequeue()
            if app:
                print(">> Reviewing Dispute:", app)
                rec = fine_list.search_by_fine_id(app.fine_id)
                if rec:
                    rec.status = "REVIEWED"
                    print(f">> Fine ID {rec.fine_id} marked as REVIEWED.")
        elif choice == '12':
            expr = input("Enter formula expression (e.g. ( 1000 + 200 ) * 2 - 100): ").strip()
            bal = FineExpressionHandler.is_balanced(expr)
            print(f">> Balanced Parentheses: {'YES' if bal else 'NO'}")
            if bal:
                try:
                    postfix = FineExpressionHandler.infix_to_postfix(expr)
                    print(f">> Postfix Notation: {postfix}")
                    res = FineExpressionHandler.evaluate_postfix(postfix)
                    print(f">> Evaluated Fine Result: ${res:.2f}")
                except Exception as e:
                    print(f">> Error evaluating formula: {e}")
        elif choice == '0':
            print("Exiting Traffic Fine Management System. Goodbye!")
            break
        else:
            print("Invalid option! Try again.")

if __name__ == "__main__":
    main()
