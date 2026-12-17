package data;

import datastructures.*;
import model.DisputeAppeal;
import model.FineRecord;
import algorithms.AdvancedAlgorithms.PatrolShift;
import algorithms.AdvancedAlgorithms.KnapsackItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * In-memory repository managing all custom data structures.
 * Preloaded with 20+ realistic citations and sample datasets for demonstration.
 */
public class DataStore {

    private static DataStore instance;

    private CustomLinkedList fineLinkedList;
    private CustomBST fineBST;
    private CustomStack<FineRecord> undoStack;
    private CustomQueue<DisputeAppeal> disputeQueue;
    private TrafficGraph junctionGraph;
    private List<PatrolShift> patrolShifts;

    private int nextFineId = 1021;
    private int nextAppealId = 501;

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    private DataStore() {
        resetDefaults();
    }

    public synchronized void resetDefaults() {
        fineLinkedList = new CustomLinkedList();
        fineBST = new CustomBST();
        undoStack = new CustomStack<>();
        disputeQueue = new CustomQueue<>();

        // Seed 20+ realistic violation records
        FineRecord[] seedRecords = new FineRecord[]{
            new FineRecord(1001, "KA-05-NB-4421", "Aarav Sharma", "Speeding (>80 km/h in 50 zone)", 2000.0, "MG Road Junction", "2026-10-01", "UNPAID"),
            new FineRecord(1002, "MH-12-DE-9988", "Priya Patel", "Red Light Jump", 1000.0, "Metro Interchange", "2026-10-02", "PAID"),
            new FineRecord(1003, "DL-01-AB-1234", "Rohan Verma", "Drunk Driving (BAC > 0.03)", 10000.0, "Highway Toll Plaza", "2026-10-03", "UNPAID"),
            new FineRecord(1004, "TN-07-JK-5566", "Ananya Reddy", "No Helmet (Rider & Pillion)", 1000.0, "Cyber Hub Cross", "2026-10-04", "CONTESTED"),
            new FineRecord(1005, "WB-02-XY-7711", "Debjit Ghosh", "Wrong Side Driving", 5000.0, "Outer Ring Road", "2026-10-05", "UNPAID"),
            new FineRecord(1006, "TS-09-PQ-3344", "Kavya Sundaram", "Using Mobile While Driving", 1500.0, "Airport Checkpost", "2026-10-06", "PAID"),
            new FineRecord(1007, "HR-26-CC-8822", "Manish Hooda", "Over Speeding (Highway Express)", 2500.0, "Highway Toll Plaza", "2026-10-06", "UNPAID"),
            new FineRecord(1008, "KL-07-AA-1122", "Rahul Menon", "No Seatbelt", 1000.0, "MG Road Junction", "2026-10-07", "PAID"),
            new FineRecord(1009, "GJ-01-FF-6655", "Bhavin Shah", "Dangerous / Rash Driving", 5000.0, "Central Police HQ Cross", "2026-10-07", "UNPAID"),
            new FineRecord(1010, "UP-32-ZZ-4499", "Alok Pandey", "Expired PUC Certificate", 1000.0, "Metro Interchange", "2026-10-08", "UNPAID"),
            new FineRecord(1011, "KA-01-MK-7788", "Deepa Krishnan", "Signal Jump & Zebra Crossing", 1500.0, "Cyber Hub Cross", "2026-10-08", "REVIEWED"),
            new FineRecord(1012, "MH-02-BB-2233", "Vikram Sawant", "Modified Exhaust / Noise", 3000.0, "Outer Ring Road", "2026-10-09", "UNPAID"),
            new FineRecord(1013, "DL-04-TR-9900", "Simran Kaur", "Triple Riding (Two-Wheeler)", 1000.0, "MG Road Junction", "2026-10-09", "UNPAID"),
            new FineRecord(1014, "RJ-14-GH-3321", "Mahesh Meena", "Illegal Parking on Flyover", 2000.0, "Metro Interchange", "2026-10-10", "PAID"),
            new FineRecord(1015, "CH-01-EE-5544", "Gurpreet Singh", "Tinted Glass beyond limit", 1000.0, "Airport Checkpost", "2026-10-10", "UNPAID"),
            new FineRecord(1016, "AP-28-KK-6677", "Suresh Raju", "Driving Without Valid License", 5000.0, "Central Police HQ Cross", "2026-10-11", "UNPAID"),
            new FineRecord(1017, "MP-09-MM-1289", "Neha Joshi", "Overloading Goods Carrier", 4000.0, "Highway Toll Plaza", "2026-10-11", "UNPAID"),
            new FineRecord(1018, "OR-02-LL-9034", "Tapan Mohapatra", "No Insurance Coverage", 2000.0, "Outer Ring Road", "2026-10-11", "PAID"),
            new FineRecord(1019, "GA-03-JJ-4411", "Anthony D'Souza", "Reckless Overtaking", 1500.0, "Cyber Hub Cross", "2026-10-12", "UNPAID"),
            new FineRecord(1020, "KA-04-VV-8800", "Sneha Hegde", "Pillion Rider No Helmet", 500.0, "MG Road Junction", "2026-10-12", "CONTESTED")
        };

        for (FineRecord r : seedRecords) {
            fineLinkedList.insertAtEnd(r);
            fineBST.insert(r);
        }

        // Seed 3 Dispute Appeals in Queue
        disputeQueue.enqueue(new DisputeAppeal(nextAppealId++, 1004, "Ananya Reddy", "Was pillion rider; camera captured faulty angle.", "2026-10-05 10:15"));
        disputeQueue.enqueue(new DisputeAppeal(nextAppealId++, 1011, "Deepa Krishnan", "Amber signal turned red while vehicle was halfway across intersection.", "2026-10-09 14:20"));
        disputeQueue.enqueue(new DisputeAppeal(nextAppealId++, 1020, "Sneha Hegde", "Helmet strap was fastened; optical reflection in photo.", "2026-10-12 09:40"));

        // Build City Traffic Graph (7 Junctions)
        String[] junctionNames = new String[]{
            "Central Police HQ", // 0
            "MG Road Junction",  // 1
            "Metro Interchange", // 2
            "Highway Toll Plaza",// 3
            "Cyber Hub Cross",   // 4
            "Outer Ring Road",   // 5
            "Airport Checkpost"  // 6
        };

        junctionGraph = new TrafficGraph(7, junctionNames);
        junctionGraph.addEdge(0, 1, 4); // HQ to MG Road (4 km)
        junctionGraph.addEdge(0, 2, 6); // HQ to Metro (6 km)
        junctionGraph.addEdge(1, 2, 3); // MG Road to Metro (3 km)
        junctionGraph.addEdge(1, 4, 7); // MG Road to Cyber Hub (7 km)
        junctionGraph.addEdge(2, 3, 8); // Metro to Highway Toll (8 km)
        junctionGraph.addEdge(2, 5, 5); // Metro to Ring Road (5 km)
        junctionGraph.addEdge(3, 5, 6); // Toll to Ring Road (6 km)
        junctionGraph.addEdge(4, 5, 4); // Cyber Hub to Ring Road (4 km)
        junctionGraph.addEdge(4, 6, 9); // Cyber Hub to Airport (9 km)
        junctionGraph.addEdge(5, 6, 11);// Ring Road to Airport (11 km)

        // Preload Patrol Shifts for Greedy Scheduling
        patrolShifts = new ArrayList<>();
        patrolShifts.add(new PatrolShift(1, "MG Road Morning Rush", 8, 10, 15));
        patrolShifts.add(new PatrolShift(2, "School Zone Speed Check", 9, 11, 8));
        patrolShifts.add(new PatrolShift(3, "Metro Interchange Surveillance", 10, 12, 12));
        patrolShifts.add(new PatrolShift(4, "Highway Freight Inspection", 11, 14, 20));
        patrolShifts.add(new PatrolShift(5, "Cyber Hub Afternoon Patrol", 13, 15, 10));
        patrolShifts.add(new PatrolShift(6, "Outer Ring Road Heavy Vehicle Check", 14, 17, 25));
        patrolShifts.add(new PatrolShift(7, "Airport Express Speed Trap", 16, 18, 14));
        patrolShifts.add(new PatrolShift(8, "Night DUI Enforcement Grid", 19, 22, 30));
    }

    // CRUD
    public synchronized FineRecord addFine(String vehicle, String driver, String violation, double amount, String location, String date) {
        int id = nextFineId++;
        FineRecord r = new FineRecord(id, vehicle, driver, violation, amount, location, date, "UNPAID");
        fineLinkedList.insertAtBeginning(r);
        fineBST.insert(r);
        undoStack.push(new FineRecord(r)); // save for undo
        return r;
    }

    public synchronized FineRecord deleteFine(int fineId) {
        FineRecord existing = fineLinkedList.searchByFineId(fineId);
        if (existing != null) {
            undoStack.push(new FineRecord(existing));
            fineLinkedList.deleteByFineId(fineId);
            fineBST.delete(fineId);
            return existing;
        }
        return null;
    }

    public synchronized FineRecord undoLastAction() {
        if (undoStack.isEmpty()) return null;
        FineRecord restored = undoStack.pop();
        // Check if fine already exists in list
        FineRecord inList = fineLinkedList.searchByFineId(restored.getFineId());
        if (inList != null) {
            // It was an add action: undo by removing
            fineLinkedList.deleteByFineId(restored.getFineId());
            fineBST.delete(restored.getFineId());
        } else {
            // It was a delete action: undo by re-inserting
            fineLinkedList.insertAtBeginning(restored);
            fineBST.insert(restored);
        }
        return restored;
    }

    public synchronized DisputeAppeal enqueueAppeal(int fineId, String name, String reason) {
        FineRecord f = fineLinkedList.searchByFineId(fineId);
        if (f != null) {
            f.setStatus("CONTESTED");
        }
        DisputeAppeal appeal = new DisputeAppeal(nextAppealId++, fineId, name, reason, "2026-10-12 11:00");
        disputeQueue.enqueue(appeal);
        return appeal;
    }

    public synchronized DisputeAppeal dequeueAppeal() {
        if (disputeQueue.isEmpty()) return null;
        DisputeAppeal appeal = disputeQueue.dequeue();
        FineRecord f = fineLinkedList.searchByFineId(appeal.getFineId());
        if (f != null) {
            f.setStatus("REVIEWED");
        }
        return appeal;
    }

    public synchronized void generateRandomFines(int count) {
        String[] vehicles = {"KA-01-EA-", "MH-04-AZ-", "DL-08-CC-", "TN-02-XY-", "TS-07-KL-"};
        String[] drivers = {"Siddharth Roy", "Meera Sen", "Vikramaditya", "Tanvi Joshi", "Harish Kumar", "Pooja Hegde"};
        String[] violations = {"Speeding", "Red Light Jump", "No Helmet", "Triple Riding", "Wrong Side", "Drunk Driving"};
        double[] amounts = {500.0, 1000.0, 1500.0, 2000.0, 5000.0, 10000.0};
        String[] locations = {"MG Road Junction", "Metro Interchange", "Highway Toll Plaza", "Cyber Hub Cross", "Outer Ring Road"};
        Random rng = new Random();

        for (int i = 0; i < count; i++) {
            String v = vehicles[rng.nextInt(vehicles.length)] + (1000 + rng.nextInt(9000));
            String d = drivers[rng.nextInt(drivers.length)];
            String viol = violations[rng.nextInt(violations.length)];
            double amt = amounts[rng.nextInt(amounts.length)];
            String loc = locations[rng.nextInt(locations.length)];
            addFine(v, d, viol, amt, loc, "2026-10-12");
        }
    }

    public List<KnapsackItem> getKnapsackItems() {
        List<KnapsackItem> list = new ArrayList<>();
        FineRecord[] all = fineLinkedList.toArray();
        int[] estimatedHours = {1, 2, 2, 3, 1, 4, 2, 3, 1, 2};
        int maxItems = Math.min(10, all.length);
        for (int i = 0; i < maxItems; i++) {
            list.add(new KnapsackItem(all[i], estimatedHours[i % estimatedHours.length]));
        }
        return list;
    }

    public CustomLinkedList getFineLinkedList() { return fineLinkedList; }
    public CustomBST getFineBST() { return fineBST; }
    public CustomStack<FineRecord> getUndoStack() { return undoStack; }
    public CustomQueue<DisputeAppeal> getDisputeQueue() { return disputeQueue; }
    public TrafficGraph getJunctionGraph() { return junctionGraph; }
    public List<PatrolShift> getPatrolShifts() { return patrolShifts; }
}
