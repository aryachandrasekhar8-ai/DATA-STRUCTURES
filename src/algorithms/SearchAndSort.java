package algorithms;

import model.FineRecord;

/**
 * Implements Searching and Sorting algorithms from scratch for Phase 3.
 * Includes benchmark counters (comparisons, execution time) for conceptual comparison.
 */
public class SearchAndSort {

    public static class SearchResult {
        public boolean found;
        public int index;
        public FineRecord record;
        public int comparisons;
        public long durationNanos;
        public String algorithm;
        public String[] steps;

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"found\":").append(found).append(",");
            sb.append("\"index\":").append(index).append(",");
            sb.append("\"record\":").append(record == null ? "null" : record.toJson()).append(",");
            sb.append("\"comparisons\":").append(comparisons).append(",");
            sb.append("\"durationNanos\":").append(durationNanos).append(",");
            sb.append("\"durationMicros\":").append(String.format("%.2f", durationNanos / 1000.0)).append(",");
            sb.append("\"algorithm\":\"").append(algorithm).append("\",");
            sb.append("\"steps\":[");
            if (steps != null) {
                for (int i = 0; i < steps.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append("\"").append(steps[i].replace("\"", "\\\"")).append("\"");
                }
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    public static class SortResult {
        public FineRecord[] sortedArray;
        public int comparisons;
        public int swapsOrMerges;
        public long durationNanos;
        public String algorithm;
        public String timeComplexity;
        public String spaceComplexity;

        public String toJson() {
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"comparisons\":").append(comparisons).append(",");
            sb.append("\"swapsOrMerges\":").append(swapsOrMerges).append(",");
            sb.append("\"durationNanos\":").append(durationNanos).append(",");
            sb.append("\"durationMicros\":").append(String.format("%.2f", durationNanos / 1000.0)).append(",");
            sb.append("\"algorithm\":\"").append(algorithm).append("\",");
            sb.append("\"timeComplexity\":\"").append(timeComplexity).append("\",");
            sb.append("\"spaceComplexity\":\"").append(spaceComplexity).append("\",");
            sb.append("\"data\":[");
            if (sortedArray != null) {
                for (int i = 0; i < sortedArray.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append(sortedArray[i].toJson());
                }
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    // ========================================================================
    // SEARCHING ALGORITHMS
    // ========================================================================

    /**
     * Linear Search: O(n) worst/average case
     */
    public static SearchResult linearSearchById(FineRecord[] arr, int targetId) {
        SearchResult res = new SearchResult();
        res.algorithm = "Linear Search (O(n))";
        res.found = false;
        res.index = -1;

        long start = System.nanoTime();
        int comps = 0;
        java.util.List<String> steps = new java.util.ArrayList<>();

        for (int i = 0; i < arr.length; i++) {
            comps++;
            steps.add(String.format("Step %d: Checked index %d [ID: %d]", comps, i, arr[i].getFineId()));
            if (arr[i].getFineId() == targetId) {
                res.found = true;
                res.index = i;
                res.record = arr[i];
                steps.add(String.format("Target ID %d found at index %d after %d comparisons.", targetId, i, comps));
                break;
            }
        }
        res.durationNanos = System.nanoTime() - start;
        res.comparisons = comps;
        res.steps = steps.toArray(new String[0]);
        return res;
    }

    /**
     * Binary Search: O(log n) worst/average case (assumes sorted by Fine ID)
     */
    public static SearchResult binarySearchById(FineRecord[] sortedArr, int targetId) {
        SearchResult res = new SearchResult();
        res.algorithm = "Binary Search (O(log n))";
        res.found = false;
        res.index = -1;

        long start = System.nanoTime();
        int comps = 0;
        int low = 0;
        int high = sortedArr.length - 1;
        java.util.List<String> steps = new java.util.ArrayList<>();

        while (low <= high) {
            comps++;
            int mid = low + (high - low) / 2;
            int midId = sortedArr[mid].getFineId();
            steps.add(String.format("Step %d: Range [%d..%d], Mid Index: %d [ID: %d]", comps, low, high, mid, midId));

            if (midId == targetId) {
                res.found = true;
                res.index = mid;
                res.record = sortedArr[mid];
                steps.add(String.format("Match found at index %d after %d comparisons!", mid, comps));
                break;
            } else if (midId < targetId) {
                steps.add(String.format("ID %d is greater than mid %d. Moving to right subarray [%d..%d]", targetId, midId, mid + 1, high));
                low = mid + 1;
            } else {
                steps.add(String.format("ID %d is smaller than mid %d. Moving to left subarray [%d..%d]", targetId, midId, low, mid - 1));
                high = mid - 1;
            }
        }

        res.durationNanos = System.nanoTime() - start;
        res.comparisons = comps;
        res.steps = steps.toArray(new String[0]);
        return res;
    }

    // ========================================================================
    // SORTING ALGORITHMS
    // ========================================================================

    /**
     * Merge Sort: O(n log n) stable divide-and-conquer sort
     */
    public static SortResult mergeSort(FineRecord[] input, String field, boolean ascending) {
        SortResult res = new SortResult();
        res.algorithm = "Merge Sort";
        res.timeComplexity = "O(n log n) Best/Avg/Worst";
        res.spaceComplexity = "O(n) Auxiliary Array";

        FineRecord[] arr = cloneArray(input);
        int[] comps = new int[]{0};
        int[] merges = new int[]{0};

        long start = System.nanoTime();
        mergeSortRec(arr, 0, arr.length - 1, field, ascending, comps, merges);
        res.durationNanos = System.nanoTime() - start;

        res.sortedArray = arr;
        res.comparisons = comps[0];
        res.swapsOrMerges = merges[0];
        return res;
    }

    private static void mergeSortRec(FineRecord[] arr, int left, int right, String field, boolean asc, int[] comps, int[] merges) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSortRec(arr, left, mid, field, asc, comps, merges);
            mergeSortRec(arr, mid + 1, right, field, asc, comps, merges);
            merge(arr, left, mid, right, field, asc, comps, merges);
        }
    }

    private static void merge(FineRecord[] arr, int left, int mid, int right, String field, boolean asc, int[] comps, int[] merges) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        FineRecord[] L = new FineRecord[n1];
        FineRecord[] R = new FineRecord[n2];

        System.arraycopy(arr, left, L, 0, n1);
        System.arraycopy(arr, mid + 1, R, 0, n2);

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            comps[0]++;
            merges[0]++;
            boolean takeLeft;
            int cmp = compareRecords(L[i], R[j], field);
            takeLeft = asc ? (cmp <= 0) : (cmp >= 0);

            if (takeLeft) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }

        while (i < n1) {
            arr[k++] = L[i++];
            merges[0]++;
        }
        while (j < n2) {
            arr[k++] = R[j++];
            merges[0]++;
        }
    }

    /**
     * Quick Sort: O(n log n) average, in-place partition sort
     */
    public static SortResult quickSort(FineRecord[] input, String field, boolean ascending) {
        SortResult res = new SortResult();
        res.algorithm = "Quick Sort";
        res.timeComplexity = "O(n log n) Avg, O(n^2) Worst";
        res.spaceComplexity = "O(log n) Call Stack";

        FineRecord[] arr = cloneArray(input);
        int[] comps = new int[]{0};
        int[] swaps = new int[]{0};

        long start = System.nanoTime();
        if (arr.length > 0) {
            quickSortRec(arr, 0, arr.length - 1, field, ascending, comps, swaps);
        }
        res.durationNanos = System.nanoTime() - start;

        res.sortedArray = arr;
        res.comparisons = comps[0];
        res.swapsOrMerges = swaps[0];
        return res;
    }

    private static void quickSortRec(FineRecord[] arr, int low, int high, String field, boolean asc, int[] comps, int[] swaps) {
        if (low < high) {
            int pi = partition(arr, low, high, field, asc, comps, swaps);
            quickSortRec(arr, low, pi - 1, field, asc, comps, swaps);
            quickSortRec(arr, pi + 1, high, field, asc, comps, swaps);
        }
    }

    private static int partition(FineRecord[] arr, int low, int high, String field, boolean asc, int[] comps, int[] swaps) {
        FineRecord pivot = arr[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            comps[0]++;
            int cmp = compareRecords(arr[j], pivot, field);
            boolean condition = asc ? (cmp <= 0) : (cmp >= 0);

            if (condition) {
                i++;
                swap(arr, i, j);
                swaps[0]++;
            }
        }

        swap(arr, i + 1, high);
        swaps[0]++;
        return i + 1;
    }

    private static void swap(FineRecord[] arr, int i, int j) {
        FineRecord temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    private static int compareRecords(FineRecord a, FineRecord b, String field) {
        if ("amount".equalsIgnoreCase(field)) {
            return Double.compare(a.getFineAmount(), b.getFineAmount());
        } else if ("vehicle".equalsIgnoreCase(field)) {
            return a.getVehicleNumber().compareToIgnoreCase(b.getVehicleNumber());
        } else if ("date".equalsIgnoreCase(field)) {
            return a.getDate().compareTo(b.getDate());
        } else {
            // Default to fineId
            return Integer.compare(a.getFineId(), b.getFineId());
        }
    }

    private static FineRecord[] cloneArray(FineRecord[] original) {
        FineRecord[] copy = new FineRecord[original.length];
        System.arraycopy(original, 0, copy, 0, original.length);
        return copy;
    }
}
