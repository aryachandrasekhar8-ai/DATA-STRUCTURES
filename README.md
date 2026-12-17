# Traffic Fine Management System

A Java and browser based DSA practical project covering the four phases in the supplied course outline. The Java application includes its own HTTP server and requires no third-party Java libraries.

## Run the application on Windows

1. Extract the ZIP file.
2. Install a Java Development Kit (JDK) if one is not already installed. The `javac` compiler must be available on PATH.
3. Double-click `run.bat`.
4. Keep the **Traffic Fine Management System** server window open. The browser opens at <http://localhost:8080>.
5. Sign in with one of these demo accounts:

   | Role | Username | Password |
   |---|---|---|
   | Chief Admin | `admin` | `traffic123` |
   | Enforcement Officer | `officer_sharma` | `patrol2026` |

The site at port 8080 is served by the Java application, which also provides the API used by the login and DSA features. Opening `web/index.html` through VS Code Live Server (usually port 5500 or 5501) starts only the static page; login and application data will not work unless the Java server is also running. If the browser reports that the backend is offline, close that page, run `run.bat`, and use <http://localhost:8080>.

If another application already uses port 8080, run `run.bat 8081` instead. The launcher opens the app on that port, and the UI will use its same-origin API automatically.

To build or start the server manually from this folder:

```bat
javac -encoding UTF-8 -sourcepath src -d bin src\Main.java
java -cp bin Main
```

Press Ctrl+C in the server window to stop it. The records are stored in memory and reset to the built-in demo data when the server restarts.

## Phase implementation check

| Phase | Requirements from the course outline | Implementation in this project |
|---|---|---|
| **1 — Linear data structures** | Fine records; linked-list storage and insert/delete/traverse; linked-list stack and queue; stack expression handling | `FineRecord` records are stored in `CustomLinkedList`, with insert, delete, search, traversal, and JSON output. `CustomStack` powers undo and expression operations; `CustomQueue` manages dispute appeals. `ExpressionEvaluator` checks parentheses, converts infix expressions to postfix, and evaluates them. These operations are connected to the Phase 1 screen and server API. |
| **2 — Hierarchical and graph structures** | Binary tree and inorder/preorder/postorder traversals; binary search tree; adjacency-list or adjacency-matrix graph; BFS or DFS | `CustomBST` stores fines by ID and supports search and all three traversals. `TrafficGraph` maintains both adjacency list and matrix and implements BFS, DFS, and shortest-path routing. The Phase 2 screen calls the corresponding endpoints. |
| **3 — Searching and sorting** | Linear and binary search; one or two sorting methods; compare efficiency; use these operations in the project workflow | `SearchAndSort` implements linear and binary search and merge sort and quicksort, reporting comparisons and elapsed time. The Phase 3 screen lets the user search and compare sorting results on the fine records. |
| **4 — Algorithmic problem solving** | Greedy, dynamic programming, or backtracking problem(s); integrate algorithm runs into the app and demonstrate use cases | `AdvancedAlgorithms` implements greedy patrol-shift scheduling, a 0/1 knapsack dynamic-programming calculation, and backtracking route search. The Phase 4 screen runs the examples against the project data and displays results. |

**Assessment:** All four phases are represented in the source code and connected to the web application. Phase 4 goes beyond the outline's “one” technique by demonstrating all three listed approaches (greedy, dynamic programming, and backtracking). This is a project implementation review, not a claim that it has been graded against any instructor-specific rubric beyond the supplied phase sheet.

## Project layout

- `src/` — Java application, data structures, algorithms, and embedded server
- `web/` — browser interface
- `run.bat` — compiles the Java source and starts the server on Windows
