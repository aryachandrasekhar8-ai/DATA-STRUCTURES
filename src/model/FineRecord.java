package model;

/**
 * Represents a traffic violation fine record (Challan).
 */
public class FineRecord {
    private int fineId;
    private String vehicleNumber;
    private String driverName;
    private String violationType;
    private double fineAmount;
    private String location;
    private String date;
    private String status; // "UNPAID", "PAID", "CONTESTED", "REVIEWED"

    public FineRecord(int fineId, String vehicleNumber, String driverName, String violationType,
                      double fineAmount, String location, String date, String status) {
        this.fineId = fineId;
        this.vehicleNumber = vehicleNumber;
        this.driverName = driverName;
        this.violationType = violationType;
        this.fineAmount = fineAmount;
        this.location = location;
        this.date = date;
        this.status = status;
    }

    // Copy constructor for undo stack and snapshots
    public FineRecord(FineRecord other) {
        this.fineId = other.fineId;
        this.vehicleNumber = other.vehicleNumber;
        this.driverName = other.driverName;
        this.violationType = other.violationType;
        this.fineAmount = other.fineAmount;
        this.location = other.location;
        this.date = other.date;
        this.status = other.status;
    }

    public int getFineId() { return fineId; }
    public void setFineId(int fineId) { this.fineId = fineId; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getViolationType() { return violationType; }
    public void setViolationType(String violationType) { this.violationType = violationType; }

    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toJson() {
        return "{" +
                "\"fineId\":" + fineId + "," +
                "\"vehicleNumber\":\"" + escape(vehicleNumber) + "\"," +
                "\"driverName\":\"" + escape(driverName) + "\"," +
                "\"violationType\":\"" + escape(violationType) + "\"," +
                "\"fineAmount\":" + fineAmount + "," +
                "\"location\":\"" + escape(location) + "\"," +
                "\"date\":\"" + escape(date) + "\"," +
                "\"status\":\"" + escape(status) + "\"" +
                "}";
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }

    @Override
    public String toString() {
        return String.format("[%d] %s - %s ($%.2f) - %s", fineId, vehicleNumber, violationType, fineAmount, status);
    }
}
