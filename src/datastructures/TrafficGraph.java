package datastructures;

/**
 * Traffic City Graph representing checkpoints, junctions, and road segments.
 * Implements Phase 2 requirements:
 * - Adjacency List representation
 * - Adjacency Matrix representation
 * - BFS (Breadth-First Search) traversal using CustomQueue
 * - DFS (Depth-First Search) traversal using CustomStack / recursion
 * - Dijkstra shortest patrol path algorithm
 */
public class TrafficGraph {

    public static class EdgeNode {
        public int target;
        public int weight; // distance in km or patrol travel time in mins
        public EdgeNode next;

        public EdgeNode(int target, int weight) {
            this.target = target;
            this.weight = weight;
            this.next = null;
        }
    }

    private final int numVertices;
    private final String[] vertexNames;
    private final EdgeNode[] adjList;
    private final int[][] adjMatrix;

    public TrafficGraph(int vertices, String[] names) {
        this.numVertices = vertices;
        this.vertexNames = names;
        this.adjList = new EdgeNode[vertices];
        this.adjMatrix = new int[vertices][vertices];
    }

    public void addEdge(int u, int v, int weight) {
        if (u < 0 || u >= numVertices || v < 0 || v >= numVertices) return;

        // Undirected graph for road networks
        // Adjacency Matrix
        adjMatrix[u][v] = weight;
        adjMatrix[v][u] = weight;

        // Adjacency List (insert at head)
        EdgeNode e1 = new EdgeNode(v, weight);
        e1.next = adjList[u];
        adjList[u] = e1;

        EdgeNode e2 = new EdgeNode(u, weight);
        e2.next = adjList[v];
        adjList[v] = e2;
    }

    public int getNumVertices() { return numVertices; }
    public String[] getVertexNames() { return vertexNames; }
    public int[][] getAdjMatrix() { return adjMatrix; }

    /**
     * Breadth-First Search (BFS) starting from startVertex using CustomQueue.
     */
    public int[] bfs(int startVertex) {
        if (startVertex < 0 || startVertex >= numVertices) startVertex = 0;

        boolean[] visited = new boolean[numVertices];
        int[] traversal = new int[numVertices];
        int count = 0;

        CustomQueue<Integer> queue = new CustomQueue<>();
        visited[startVertex] = true;
        queue.enqueue(startVertex);

        while (!queue.isEmpty()) {
            int u = queue.dequeue();
            traversal[count++] = u;

            // Visit neighbors via adjList
            EdgeNode curr = adjList[u];
            while (curr != null) {
                int v = curr.target;
                if (!visited[v]) {
                    visited[v] = true;
                    queue.enqueue(v);
                }
                curr = curr.next;
            }
        }

        // Return actual visited elements
        int[] result = new int[count];
        System.arraycopy(traversal, 0, result, 0, count);
        return result;
    }

    /**
     * Depth-First Search (DFS) starting from startVertex using CustomStack.
     */
    public int[] dfs(int startVertex) {
        if (startVertex < 0 || startVertex >= numVertices) startVertex = 0;

        boolean[] visited = new boolean[numVertices];
        int[] traversal = new int[numVertices];
        int count = 0;

        CustomStack<Integer> stack = new CustomStack<>();
        stack.push(startVertex);

        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (!visited[u]) {
                visited[u] = true;
                traversal[count++] = u;

                EdgeNode curr = adjList[u];
                while (curr != null) {
                    if (!visited[curr.target]) {
                        stack.push(curr.target);
                    }
                    curr = curr.next;
                }
            }
        }

        int[] result = new int[count];
        System.arraycopy(traversal, 0, result, 0, count);
        return result;
    }

    /**
     * Dijkstra Shortest Path algorithm from source to all vertices.
     * Returns shortest distance array and parent array for path reconstruction.
     */
    public int[] dijkstra(int src, int[] parent) {
        int[] dist = new int[numVertices];
        boolean[] sptSet = new boolean[numVertices];

        for (int i = 0; i < numVertices; i++) {
            dist[i] = Integer.MAX_VALUE;
            sptSet[i] = false;
            if (parent != null) parent[i] = -1;
        }

        dist[src] = 0;

        for (int count = 0; count < numVertices - 1; count++) {
            int u = minDistance(dist, sptSet);
            if (u == -1) break;
            sptSet[u] = true;

            EdgeNode curr = adjList[u];
            while (curr != null) {
                int v = curr.target;
                int weight = curr.weight;
                if (!sptSet[v] && dist[u] != Integer.MAX_VALUE && dist[u] + weight < dist[v]) {
                    dist[v] = dist[u] + weight;
                    if (parent != null) parent[v] = u;
                }
                curr = curr.next;
            }
        }
        return dist;
    }

    private int minDistance(int[] dist, boolean[] sptSet) {
        int min = Integer.MAX_VALUE, minIndex = -1;
        for (int v = 0; v < numVertices; v++) {
            if (!sptSet[v] && dist[v] <= min) {
                min = dist[v];
                minIndex = v;
            }
        }
        return minIndex;
    }

    /**
     * Reconstruct path string from parent array
     */
    public String getPathString(int dest, int[] parent) {
        if (dest < 0 || dest >= numVertices || parent == null) return "";
        StringBuilder sb = new StringBuilder();
        int curr = dest;
        CustomStack<Integer> pathStack = new CustomStack<>();
        while (curr != -1) {
            pathStack.push(curr);
            curr = parent[curr];
        }

        boolean first = true;
        while (!pathStack.isEmpty()) {
            int node = pathStack.pop();
            if (!first) sb.append(" -> ");
            sb.append(vertexNames[node]);
            first = false;
        }
        return sb.toString();
    }

    /**
     * Serializes graph representation to JSON
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder("{");

        // Vertices
        sb.append("\"vertices\":[");
        for (int i = 0; i < numVertices; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"id\":").append(i).append(",\"name\":\"").append(escape(vertexNames[i])).append("\"}");
        }
        sb.append("],");

        // Adjacency Matrix
        sb.append("\"adjacencyMatrix\":[");
        for (int i = 0; i < numVertices; i++) {
            if (i > 0) sb.append(",");
            sb.append("[");
            for (int j = 0; j < numVertices; j++) {
                if (j > 0) sb.append(",");
                sb.append(adjMatrix[i][j]);
            }
            sb.append("]");
        }
        sb.append("],");

        // Adjacency List
        sb.append("\"adjacencyList\":[");
        for (int i = 0; i < numVertices; i++) {
            if (i > 0) sb.append(",");
            sb.append("{\"vertex\":\"").append(escape(vertexNames[i])).append("\",\"neighbors\":[");
            EdgeNode curr = adjList[i];
            boolean first = true;
            while (curr != null) {
                if (!first) sb.append(",");
                sb.append("{\"targetId\":").append(curr.target)
                  .append(",\"targetName\":\"").append(escape(vertexNames[curr.target]))
                  .append("\",\"weight\":").append(curr.weight).append("}");
                first = false;
                curr = curr.next;
            }
            sb.append("]}");
        }
        sb.append("]}");

        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }
}
