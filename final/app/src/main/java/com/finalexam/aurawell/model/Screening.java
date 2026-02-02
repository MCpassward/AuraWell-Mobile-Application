package com.finalexam.aurawell.model;

/**
 * Screening model for displaying screening results
 */
public class Screening {
    private String patientName;
    private String date;
    private int score;
    private String severity;
    
    public Screening(String patientName, String date, int score, String severity) {
        this.patientName = patientName;
        this.date = date;
        this.score = score;
        this.severity = severity;
    }
    
    public String getPatientName() {
        return patientName;
    }
    
    public String getDate() {
        return date;
    }
    
    public int getScore() {
        return score;
    }
    
    public String getSeverity() {
        return severity;
    }
}
