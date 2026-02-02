package com.finalexam.aurawell.model;

public class ReferralItem {
    private String referralId;
    private String patientId;
    private String status;
    private String priority;
    private String description;
    
    public ReferralItem(String referralId, String patientId, String status, String priority, String description) {
        this.referralId = referralId;
        this.patientId = patientId;
        this.status = status;
        this.priority = priority;
        this.description = description;
    }
    
    public String getReferralId() { return referralId; }
    public String getPatientId() { return patientId; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public String getDescription() { return description; }
    
    public String getStatusDisplay() {
        return status.substring(0, 1).toUpperCase() + status.substring(1);
    }
    
    public String getPriorityDisplay() {
        if (priority.equals("stat")) return "STAT (Emergency)";
        return priority.substring(0, 1).toUpperCase() + priority.substring(1);
    }
}
