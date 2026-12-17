package model;

/**
 * Represents a citizen dispute appeal for a traffic violation.
 * Handled via a FIFO Queue.
 */
public class DisputeAppeal {
    private int appealId;
    private int fineId;
    private String citizenName;
    private String reason;
    private String submissionTime;

    public DisputeAppeal(int appealId, int fineId, String citizenName, String reason, String submissionTime) {
        this.appealId = appealId;
        this.fineId = fineId;
        this.citizenName = citizenName;
        this.reason = reason;
        this.submissionTime = submissionTime;
    }

    public int getAppealId() { return appealId; }
    public int getFineId() { return fineId; }
    public String getCitizenName() { return citizenName; }
    public String getReason() { return reason; }
    public String getSubmissionTime() { return submissionTime; }

    public String toJson() {
        return "{" +
                "\"appealId\":" + appealId + "," +
                "\"fineId\":" + fineId + "," +
                "\"citizenName\":\"" + escape(citizenName) + "\"," +
                "\"reason\":\"" + escape(reason) + "\"," +
                "\"submissionTime\":\"" + escape(submissionTime) + "\"" +
                "}";
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }

    @Override
    public String toString() {
        return String.format("Appeal #%d [Fine #%d]: %s - %s", appealId, fineId, citizenName, reason);
    }
}
