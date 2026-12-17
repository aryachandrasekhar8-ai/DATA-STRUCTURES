package server;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import data.DataStore;
import datastructures.CustomBST;
import datastructures.ExpressionEvaluator;
import model.DisputeAppeal;
import model.FineRecord;
import algorithms.SearchAndSort;
import algorithms.AdvancedAlgorithms;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Embedded HTTP Server powered by built-in jdk.httpserver.
 * Zero external libraries needed!
 */
public class TrafficServer {

    private final int port;
    private HttpServer server;
    private final String webRoot;

    public TrafficServer(int port, String webRoot) {
        this.port = port;
        this.webRoot = webRoot;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        CorsFilter cors = new CorsFilter();

        // Static files handler
        registerContext("/", new StaticFileHandler(webRoot), cors);

        // REST API Handlers
        registerContext("/api/auth/login", new AuthHandler(), cors);
        registerContext("/api/fines", new FinesHandler(), cors);
        registerContext("/api/queue", new QueueHandler(), cors);
        registerContext("/api/expression/eval", new ExpressionHandler(), cors);
        registerContext("/api/bst", new BSTHandler(), cors);
        registerContext("/api/graph", new GraphHandler(), cors);
        registerContext("/api/search", new SearchHandler(), cors);
        registerContext("/api/sort", new SortHandler(), cors);
        registerContext("/api/algorithms", new AlgorithmsHandler(), cors);
        registerContext("/api/data", new DataActionHandler(), cors);

        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("==============================================================");
        System.out.println("  TRAFFIC FINE MANAGEMENT SYSTEM (DSA PRACTICAL SUITE)");
        System.out.println("  Server running at: http://localhost:" + port);
        System.out.println("==============================================================");
    }

    private void registerContext(String path, HttpHandler handler, CorsFilter cors) {
        HttpContext ctx = server.createContext(path, handler);
        ctx.getFilters().add(cors);
    }

    static class CorsFilter extends Filter {
        @Override
        public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS, PUT");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With, Accept");
            exchange.getResponseHeaders().set("Access-Control-Max-Age", "86400");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }
            chain.doFilter(exchange);
        }

        @Override
        public String description() {
            return "CORS Filter";
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // ========================================================================
    // HELPER METHODS
    // ========================================================================

    public static boolean handlePreflight(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
            exchange.getResponseHeaders().set("Access-Control-Max-Age", "86400");
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    public static void sendResponse(HttpExchange exchange, int statusCode, String response, String contentType) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    public static String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    public static Map<String, String> parseQueryParams(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            try {
                String k = URLDecoder.decode(kv[0], "UTF-8");
                String v = kv.length > 1 ? URLDecoder.decode(kv[1], "UTF-8") : "";
                map.put(k, v);
            } catch (Exception ignored) {}
        }
        return map;
    }

    public static Map<String, String> parseJsonMap(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        String trimmed = json.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
            // Simple JSON key-value parser for flat objects
            String[] tokens = trimmed.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            for (String tok : tokens) {
                String[] kv = tok.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                if (kv.length == 2) {
                    String key = kv[0].trim().replaceAll("^\"|\"$", "");
                    String val = kv[1].trim().replaceAll("^\"|\"$", "");
                    map.put(key, val);
                }
            }
        }
        return map;
    }

    // ========================================================================
    // STATIC FILE HANDLER
    // ========================================================================

    static class StaticFileHandler implements HttpHandler {
        private final String baseDir;

        public StaticFileHandler(String baseDir) {
            this.baseDir = baseDir;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String pathStr = exchange.getRequestURI().getPath();
            if (pathStr.equals("/") || pathStr.isEmpty()) {
                pathStr = "/index.html";
            }

            Path filePath = Paths.get(baseDir, pathStr.substring(1));
            File file = filePath.toFile();

            if (!file.exists() || file.isDirectory()) {
                sendResponse(exchange, 404, "404 Not Found: " + pathStr, "text/plain");
                return;
            }

            String mimeType = "application/octet-stream";
            if (pathStr.endsWith(".html")) mimeType = "text/html";
            else if (pathStr.endsWith(".css")) mimeType = "text/css";
            else if (pathStr.endsWith(".js")) mimeType = "application/javascript";
            else if (pathStr.endsWith(".json")) mimeType = "application/json";
            else if (pathStr.endsWith(".png")) mimeType = "image/png";
            else if (pathStr.endsWith(".svg")) mimeType = "image/svg+xml";

            byte[] bytes = Files.readAllBytes(filePath);
            exchange.getResponseHeaders().set("Content-Type", mimeType);
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // ========================================================================
    // AUTH HANDLER
    // ========================================================================

    static class AuthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readRequestBody(exchange);
                Map<String, String> data = parseJsonMap(body);
                String user = data.getOrDefault("username", "");
                String pass = data.getOrDefault("password", "");

                // Credentials:
                // 1. admin / traffic123
                // 2. officer_sharma / patrol2026
                if ("admin".equalsIgnoreCase(user) && "traffic123".equals(pass)) {
                    String json = "{\"success\":true,\"username\":\"admin\",\"name\":\"Chief Admin Rao\",\"role\":\"Traffic Commissioner\"}";
                    sendResponse(exchange, 200, json, "application/json");
                    return;
                } else if ("officer_sharma".equalsIgnoreCase(user) && "patrol2026".equals(pass)) {
                    String json = "{\"success\":true,\"username\":\"officer_sharma\",\"name\":\"Inspector Sharma\",\"role\":\"Enforcement Officer\"}";
                    sendResponse(exchange, 200, json, "application/json");
                    return;
                } else {
                    String json = "{\"success\":false,\"message\":\"Invalid credentials. Use admin / traffic123 or officer_sharma / patrol2026\"}";
                    sendResponse(exchange, 401, json, "application/json");
                    return;
                }
            }
            sendResponse(exchange, 405, "Method Not Allowed", "text/plain");
        }
    }

    // ========================================================================
    // FINES HANDLER (Linked List & CRUD)
    // ========================================================================

    static class FinesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            DataStore store = DataStore.getInstance();

            if ("GET".equalsIgnoreCase(method)) {
                // Return all fines from linked list
                String json = store.getFineLinkedList().toJson();
                sendResponse(exchange, 200, json, "application/json");
            } else if ("POST".equalsIgnoreCase(method)) {
                if (path.endsWith("/add")) {
                    String body = readRequestBody(exchange);
                    Map<String, String> map = parseJsonMap(body);
                    String vehicle = map.getOrDefault("vehicleNumber", "UNKNOWN");
                    String driver = map.getOrDefault("driverName", "Driver");
                    String viol = map.getOrDefault("violationType", "Speeding");
                    double amount = 1000.0;
                    try { amount = Double.parseDouble(map.getOrDefault("fineAmount", "1000")); } catch (Exception ignored) {}
                    String loc = map.getOrDefault("location", "City Checkpoint");
                    String date = map.getOrDefault("date", "2026-10-12");

                    FineRecord created = store.addFine(vehicle, driver, viol, amount, loc, date);
                    sendResponse(exchange, 201, created.toJson(), "application/json");
                } else if (path.endsWith("/undo")) {
                    FineRecord restored = store.undoLastAction();
                    if (restored != null) {
                        sendResponse(exchange, 200, "{\"success\":true,\"record\":" + restored.toJson() + "}", "application/json");
                    } else {
                        sendResponse(exchange, 200, "{\"success\":false,\"message\":\"Undo stack is empty\"}", "application/json");
                    }
                } else {
                    sendResponse(exchange, 400, "Invalid endpoint", "text/plain");
                }
            } else if ("DELETE".equalsIgnoreCase(method)) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int id = Integer.parseInt(query.getOrDefault("id", "0"));
                FineRecord deleted = store.deleteFine(id);
                if (deleted != null) {
                    sendResponse(exchange, 200, "{\"success\":true,\"deleted\":" + deleted.toJson() + "}", "application/json");
                } else {
                    sendResponse(exchange, 404, "{\"success\":false,\"message\":\"Fine ID not found\"}", "application/json");
                }
            } else {
                sendResponse(exchange, 405, "Method Not Allowed", "text/plain");
            }
        }
    }

    // ========================================================================
    // QUEUE HANDLER (Dispute Appeals FIFO)
    // ========================================================================

    static class QueueHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                // List queue elements
                StringBuilder sb = new StringBuilder("[");
                datastructures.CustomQueue.QueueNode<DisputeAppeal> curr = store.getDisputeQueue().getFront();
                boolean first = true;
                while (curr != null) {
                    if (!first) sb.append(",");
                    sb.append(curr.data.toJson());
                    first = false;
                    curr = curr.next;
                }
                sb.append("]");
                sendResponse(exchange, 200, sb.toString(), "application/json");
            } else if ("POST".equalsIgnoreCase(method)) {
                String path = exchange.getRequestURI().getPath();
                if (path.endsWith("/enqueue")) {
                    String body = readRequestBody(exchange);
                    Map<String, String> map = parseJsonMap(body);
                    int fineId = Integer.parseInt(map.getOrDefault("fineId", "0"));
                    String name = map.getOrDefault("citizenName", "Citizen");
                    String reason = map.getOrDefault("reason", "Contesting citation accuracy");

                    DisputeAppeal appeal = store.enqueueAppeal(fineId, name, reason);
                    sendResponse(exchange, 201, appeal.toJson(), "application/json");
                } else if (path.endsWith("/dequeue")) {
                    DisputeAppeal appeal = store.dequeueAppeal();
                    if (appeal != null) {
                        sendResponse(exchange, 200, "{\"success\":true,\"appeal\":" + appeal.toJson() + "}", "application/json");
                    } else {
                        sendResponse(exchange, 200, "{\"success\":false,\"message\":\"Queue is empty\"}", "application/json");
                    }
                }
            }
        }
    }

    // ========================================================================
    // EXPRESSION EVALUATOR HANDLER
    // ========================================================================

    static class ExpressionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readRequestBody(exchange);
                Map<String, String> map = parseJsonMap(body);
                String expr = map.getOrDefault("expression", "");
                ExpressionEvaluator.EvaluationResult res = ExpressionEvaluator.process(expr);
                sendResponse(exchange, 200, res.toJson(), "application/json");
            }
        }
    }

    // ========================================================================
    // BST HANDLER
    // ========================================================================

    static class BSTHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/tree")) {
                sendResponse(exchange, 200, store.getFineBST().toJsonTree(), "application/json");
            } else if (path.endsWith("/traversals")) {
                CustomBST bst = store.getFineBST();
                FineRecord[] in = bst.inOrderTraversal();
                FineRecord[] pre = bst.preOrderTraversal();
                FineRecord[] post = bst.postOrderTraversal();

                StringBuilder sb = new StringBuilder("{");
                sb.append("\"inorder\":").append(recordsToJson(in)).append(",");
                sb.append("\"preorder\":").append(recordsToJson(pre)).append(",");
                sb.append("\"postorder\":").append(recordsToJson(post));
                sb.append("}");
                sendResponse(exchange, 200, sb.toString(), "application/json");
            } else if (path.endsWith("/search")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int id = Integer.parseInt(query.getOrDefault("id", "0"));
                FineRecord found = store.getFineBST().search(id);
                if (found != null) {
                    sendResponse(exchange, 200, "{\"found\":true,\"record\":" + found.toJson() + "}", "application/json");
                } else {
                    sendResponse(exchange, 200, "{\"found\":false,\"message\":\"Record not found in BST\"}", "application/json");
                }
            }
        }

        private String recordsToJson(FineRecord[] arr) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < arr.length; i++) {
                if (arr[i] == null) continue;
                if (i > 0) sb.append(",");
                sb.append(arr[i].toJson());
            }
            sb.append("]");
            return sb.toString();
        }
    }

    // ========================================================================
    // GRAPH HANDLER
    // ========================================================================

    static class GraphHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/bfs")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int start = Integer.parseInt(query.getOrDefault("start", "0"));
                int[] traversal = store.getJunctionGraph().bfs(start);
                String[] names = store.getJunctionGraph().getVertexNames();

                StringBuilder sb = new StringBuilder("{\"start\":" + start + ",\"traversal\":[");
                for (int i = 0; i < traversal.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append("{\"id\":").append(traversal[i]).append(",\"name\":\"").append(names[traversal[i]]).append("\"}");
                }
                sb.append("]}");
                sendResponse(exchange, 200, sb.toString(), "application/json");
            } else if (path.endsWith("/dfs")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int start = Integer.parseInt(query.getOrDefault("start", "0"));
                int[] traversal = store.getJunctionGraph().dfs(start);
                String[] names = store.getJunctionGraph().getVertexNames();

                StringBuilder sb = new StringBuilder("{\"start\":" + start + ",\"traversal\":[");
                for (int i = 0; i < traversal.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append("{\"id\":").append(traversal[i]).append(",\"name\":\"").append(names[traversal[i]]).append("\"}");
                }
                sb.append("]}");
                sendResponse(exchange, 200, sb.toString(), "application/json");
            } else if (path.endsWith("/shortest-path")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int src = Integer.parseInt(query.getOrDefault("src", "0"));
                int dest = Integer.parseInt(query.getOrDefault("dest", "6"));
                int[] parent = new int[store.getJunctionGraph().getNumVertices()];
                int[] dist = store.getJunctionGraph().dijkstra(src, parent);
                String pathStr = store.getJunctionGraph().getPathString(dest, parent);

                String json = String.format("{\"src\":%d,\"dest\":%d,\"distanceKm\":%d,\"path\":\"%s\"}",
                        src, dest, dist[dest], pathStr);
                sendResponse(exchange, 200, json, "application/json");
            } else {
                // Entire graph structure
                sendResponse(exchange, 200, store.getJunctionGraph().toJson(), "application/json");
            }
        }
    }

    // ========================================================================
    // SEARCH HANDLER
    // ========================================================================

    static class SearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            String type = query.getOrDefault("type", "linear");
            int id = Integer.parseInt(query.getOrDefault("id", "1001"));

            SearchAndSort.SearchResult res;
            if ("binary".equalsIgnoreCase(type)) {
                // Binary search requires sorted array by ID
                FineRecord[] sorted = SearchAndSort.quickSort(store.getFineLinkedList().toArray(), "id", true).sortedArray;
                res = SearchAndSort.binarySearchById(sorted, id);
            } else {
                res = SearchAndSort.linearSearchById(store.getFineLinkedList().toArray(), id);
            }
            sendResponse(exchange, 200, res.toJson(), "application/json");
        }
    }

    // ========================================================================
    // SORT HANDLER
    // ========================================================================

    static class SortHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            String algo = query.getOrDefault("algo", "quicksort");
            String field = query.getOrDefault("field", "amount");
            boolean asc = Boolean.parseBoolean(query.getOrDefault("asc", "true"));

            FineRecord[] records = store.getFineLinkedList().toArray();
            SearchAndSort.SortResult res;
            if ("mergesort".equalsIgnoreCase(algo)) {
                res = SearchAndSort.mergeSort(records, field, asc);
            } else {
                res = SearchAndSort.quickSort(records, field, asc);
            }
            sendResponse(exchange, 200, res.toJson(), "application/json");
        }
    }

    // ========================================================================
    // ADVANCED ALGORITHMS HANDLER (Greedy, DP, Backtracking)
    // ========================================================================

    static class AlgorithmsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/greedy")) {
                AdvancedAlgorithms.GreedyResult res = AdvancedAlgorithms.solveGreedyPatrol(store.getPatrolShifts());
                sendResponse(exchange, 200, res.toJson(), "application/json");
            } else if (path.endsWith("/knapsack")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int capacity = Integer.parseInt(query.getOrDefault("capacity", "8"));
                AdvancedAlgorithms.DPResult res = AdvancedAlgorithms.solveKnapsack(store.getKnapsackItems(), capacity);
                sendResponse(exchange, 200, res.toJson(), "application/json");
            } else if (path.endsWith("/backtracking")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int src = Integer.parseInt(query.getOrDefault("src", "0"));
                int dest = Integer.parseInt(query.getOrDefault("dest", "5"));
                AdvancedAlgorithms.BacktrackingResult res = AdvancedAlgorithms.findPatrolRoutes(
                        store.getJunctionGraph().getAdjMatrix(),
                        store.getJunctionGraph().getVertexNames(),
                        src, dest
                );
                sendResponse(exchange, 200, res.toJson(), "application/json");
            }
        }
    }

    // ========================================================================
    // DATA ACTIONS (Reset, Random Generator)
    // ========================================================================

    static class DataActionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            DataStore store = DataStore.getInstance();
            String path = exchange.getRequestURI().getPath();

            if (path.endsWith("/reset")) {
                store.resetDefaults();
                sendResponse(exchange, 200, "{\"success\":true,\"message\":\"Data restored to default 20 records\"}", "application/json");
            } else if (path.endsWith("/generate")) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int count = Integer.parseInt(query.getOrDefault("count", "10"));
                store.generateRandomFines(count);
                sendResponse(exchange, 200, "{\"success\":true,\"totalRecords\":" + store.getFineLinkedList().size() + "}", "application/json");
            }
        }
    }
}
