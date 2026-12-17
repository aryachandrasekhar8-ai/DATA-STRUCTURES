package algorithms;

import model.FineRecord;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 4: Basic Algorithmic Problem Solving (CLO3)
 * 1. Greedy Technique: Traffic Patrol Shift Scheduling (Activity Selection)
 * 2. Dynamic Programming: 0/1 Knapsack Fine Collection Recovery Maximizer
 * 3. Backtracking: Checkpoint Patrol Intercept Route Finder
 */
public class AdvancedAlgorithms {

    // ========================================================================
    // 1. GREEDY TECHNIQUE: PATROL SHIFT SCHEDULING (Activity Selection)
    // ========================================================================

    public static class PatrolShift {
        public int id;
        public String checkpointName;
        public int startHour; // in 24h format e.g. 8 for 08:00
        public int endHour;   // e.g. 10 for 10:00
        public int expectedViolations;

        public PatrolShift(int id, String checkpointName, int startHour, int endHour, int expectedViolations) {
            this.id = id;
            this.checkpointName = checkpointName;
            this.startHour = startHour;
            this.endHour = endHour;
            this.expectedViolations = expectedViolations;
        }

        public String toJson() {
            return String.format("{\"id\":%d,\"checkpointName\":\"%s\",\"startHour\":%d,\"endHour\":%d,\"expectedViolations\":%d}",
                    id, checkpointName, startHour, endHour, expectedViolations);
        }
    }

    public static class GreedyResult {
        public List<PatrolShift> allShifts;
        public List<PatrolShift> selectedShifts;
        public List<String> decisionLog;

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"totalAvailable\":").append(allShifts.size()).append(",");
            sb.append("\"totalSelected\":").append(selectedShifts.size()).append(",");
            sb.append("\"selected\":[");
            for (int i = 0; i < selectedShifts.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(selectedShifts.get(i).toJson());
            }
            sb.append("],\"all\":[");
            for (int i = 0; i < allShifts.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(allShifts.get(i).toJson());
            }
            sb.append("],\"decisionLog\":[");
            for (int i = 0; i < decisionLog.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(decisionLog.get(i).replace("\"", "\\\"")).append("\"");
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    public static GreedyResult solveGreedyPatrol(List<PatrolShift> shifts) {
        GreedyResult res = new GreedyResult();
        res.allShifts = new ArrayList<>(shifts);
        res.selectedShifts = new ArrayList<>();
        res.decisionLog = new ArrayList<>();

        // Sort shifts greedily by earliest endHour (Finish Time)
        res.allShifts.sort((a, b) -> Integer.compare(a.endHour, b.endHour));
        res.decisionLog.add("Greedy Criterion: Sorted patrol shifts by Earliest Finish Time (End Hour).");

        int lastEndTime = -1;
        for (PatrolShift s : res.allShifts) {
            if (s.startHour >= lastEndTime) {
                res.selectedShifts.add(s);
                res.decisionLog.add(String.format("Accepted Shift #%d (%s: %02d:00 - %02d:00): Starts at %02d:00 >= Previous End %02d:00",
                        s.id, s.checkpointName, s.startHour, s.endHour, s.startHour, Math.max(0, lastEndTime)));
                lastEndTime = s.endHour;
            } else {
                res.decisionLog.add(String.format("Rejected Shift #%d (%s: %02d:00 - %02d:00): Overlaps with previous shift ending at %02d:00",
                        s.id, s.checkpointName, s.startHour, s.endHour, lastEndTime));
            }
        }
        return res;
    }

    // ========================================================================
    // 2. DYNAMIC PROGRAMMING: 0/1 KNAPSACK FOR FINE RECOVERY MAXIMIZATION
    // ========================================================================

    public static class KnapsackItem {
        public FineRecord record;
        public int auditHours;  // weight
        public double fineAmount; // value

        public KnapsackItem(FineRecord record, int auditHours) {
            this.record = record;
            this.auditHours = auditHours;
            this.fineAmount = record.getFineAmount();
        }
    }

    public static class DPResult {
        public int maxCapacityHours;
        public double maxFineRecovered;
        public List<FineRecord> selectedFines;
        public int[][] dpTable;
        public int numItems;

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"maxCapacityHours\":").append(maxCapacityHours).append(",");
            sb.append("\"maxFineRecovered\":").append(maxFineRecovered).append(",");
            sb.append("\"selectedFines\":[");
            for (int i = 0; i < selectedFines.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(selectedFines.get(i).toJson());
            }
            sb.append("],");

            // DP Table matrix
            sb.append("\"dpTable\":[");
            for (int i = 0; i <= numItems; i++) {
                if (i > 0) sb.append(",");
                sb.append("[");
                for (int w = 0; w <= maxCapacityHours; w++) {
                    if (w > 0) sb.append(",");
                    sb.append(dpTable[i][w]);
                }
                sb.append("]");
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    public static DPResult solveKnapsack(List<KnapsackItem> items, int capacityHours) {
        int n = items.size();
        // Values rounded to integer for standard DP table display
        int[] weights = new int[n + 1];
        int[] values = new int[n + 1];

        for (int i = 1; i <= n; i++) {
            weights[i] = items.get(i - 1).auditHours;
            values[i] = (int) items.get(i - 1).fineAmount;
        }

        int[][] dp = new int[n + 1][capacityHours + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= capacityHours; w++) {
                if (weights[i] <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], dp[i - 1][w - weights[i]] + values[i]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        // Backtrack to find chosen items
        List<FineRecord> chosen = new ArrayList<>();
        int resVal = dp[n][capacityHours];
        int w = capacityHours;

        for (int i = n; i > 0 && resVal > 0; i--) {
            if (resVal != dp[i - 1][w]) {
                // Item i was included
                chosen.add(items.get(i - 1).record);
                resVal -= values[i];
                w -= weights[i];
            }
        }

        DPResult result = new DPResult();
        result.maxCapacityHours = capacityHours;
        result.maxFineRecovered = dp[n][capacityHours];
        result.selectedFines = chosen;
        result.dpTable = dp;
        result.numItems = n;
        return result;
    }

    // ========================================================================
    // 3. BACKTRACKING: CHECKPOINT PATROL INTERCEPT ROUTE FINDER
    // ========================================================================

    public static class BacktrackingResult {
        public String startJunction;
        public String destinationJunction;
        public List<List<String>> allPaths;
        public int totalPathsFound;

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"startJunction\":\"").append(startJunction).append("\",");
            sb.append("\"destinationJunction\":\"").append(destinationJunction).append("\",");
            sb.append("\"totalPathsFound\":").append(totalPathsFound).append(",");
            sb.append("\"paths\":[");
            for (int i = 0; i < allPaths.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("[");
                List<String> p = allPaths.get(i);
                for (int j = 0; j < p.size(); j++) {
                    if (j > 0) sb.append(",");
                    sb.append("\"").append(p.get(j)).append("\"");
                }
                sb.append("]");
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    public static BacktrackingResult findPatrolRoutes(int[][] adjMatrix, String[] names, int src, int dest) {
        BacktrackingResult res = new BacktrackingResult();
        res.startJunction = names[src];
        res.destinationJunction = names[dest];
        res.allPaths = new ArrayList<>();

        boolean[] visited = new boolean[names.length];
        List<Integer> currentPath = new ArrayList<>();

        currentPath.add(src);
        visited[src] = true;

        backtrackDFS(adjMatrix, names, src, dest, visited, currentPath, res.allPaths);

        res.totalPathsFound = res.allPaths.size();
        return res;
    }

    private static void backtrackDFS(int[][] matrix, String[] names, int u, int dest,
                                     boolean[] visited, List<Integer> currentPath, List<List<String>> allPaths) {
        if (u == dest) {
            List<String> pathNames = new ArrayList<>();
            for (int node : currentPath) {
                pathNames.add(names[node]);
            }
            allPaths.add(pathNames);
            return;
        }

        for (int v = 0; v < matrix.length; v++) {
            if (matrix[u][v] > 0 && !visited[v]) {
                // Choose
                visited[v] = true;
                currentPath.add(v);

                // Explore
                backtrackDFS(matrix, names, v, dest, visited, currentPath, allPaths);

                // Backtrack (Un-choose)
                currentPath.remove(currentPath.size() - 1);
                visited[v] = false;
            }
        }
    }
}
