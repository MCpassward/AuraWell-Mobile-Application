package com.finalexam.aurawell.model;

public class ScreeningHistory {
    private String screeningId;
    private String patientId;
    private String patientName;
    private int totalScore;
    private String severity;
    private String date;
    private String birthDate;
    private long timestamp;
    
    public ScreeningHistory(String screeningId, String patientId, String patientName, 
                           int totalScore, String severity, String date, String birthDate, long timestamp) {
        this.screeningId = screeningId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.totalScore = totalScore;
        this.severity = severity;
        this.date = date;
        this.birthDate = birthDate;
        this.timestamp = timestamp;
    }
    
    public String getScreeningId() { return screeningId; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public int getTotalScore() { return totalScore; }
    public String getSeverity() { return severity; }
    public String getDate() { return date; }
    public String getBirthDate() { return birthDate; }
    public long getTimestamp() { return timestamp; }
    
    public static String getSeverityFromScore(int score) {
        if (score <= 4) return "Minimal";
        if (score <= 9) return "Mild";
        if (score <= 14) return "Moderate";
        if (score <= 19) return "Moderately Severe";
        return "Severe";
    }
    
    public static int getSeverityColor(String severity) {
        switch (severity) {
            case "Minimal": return android.graphics.Color.parseColor("#00A651");
            case "Mild": return android.graphics.Color.parseColor("#8BC34A");
            case "Moderate": return android.graphics.Color.parseColor("#FF9800");
            case "Moderately Severe": return android.graphics.Color.parseColor("#FF5722");
            case "Severe": return android.graphics.Color.parseColor("#D32F2F");
            default: return android.graphics.Color.GRAY;
        }
    }
}
