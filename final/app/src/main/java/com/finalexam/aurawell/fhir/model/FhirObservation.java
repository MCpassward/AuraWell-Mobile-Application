package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;

/**
 * FHIR Observation resource
 * Used to store PHQ-9 total score
 */
public class FhirObservation {
    
    @SerializedName("resourceType")
    private String resourceType = "Observation";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("status")
    private String status = "final";
    
    @SerializedName("code")
    private CodeableConcept code;
    
    @SerializedName("subject")
    private Reference subject; // Reference to Patient
    
    @SerializedName("effectiveDateTime")
    private String effectiveDateTime; // ISO 8601
    
    @SerializedName("valueInteger")
    private int valueInteger; // PHQ-9 score (0-27)
    
    // Constructor
    public FhirObservation() {}
    
    public FhirObservation(String id, String patientId, String effectiveDateTime, int score) {
        this.id = id;
        this.code = new CodeableConcept("PHQ-9 Total Score");
        this.subject = new Reference("Patient/" + patientId);
        this.effectiveDateTime = effectiveDateTime;
        this.valueInteger = score;
    }
    
    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public CodeableConcept getCode() { return code; }
    public void setCode(CodeableConcept code) { this.code = code; }
    public Reference getSubject() { return subject; }
    public void setSubject(Reference subject) { this.subject = subject; }
    public String getEffectiveDateTime() { return effectiveDateTime; }
    public void setEffectiveDateTime(String effectiveDateTime) { this.effectiveDateTime = effectiveDateTime; }
    public int getValueInteger() { return valueInteger; }
    public void setValueInteger(int valueInteger) { this.valueInteger = valueInteger; }
    
    // Nested classes
    public static class Reference {
        @SerializedName("reference")
        private String reference;
        
        public Reference() {}
        
        public Reference(String reference) {
            this.reference = reference;
        }
        
        public String getReference() { return reference; }
        public void setReference(String reference) { this.reference = reference; }
    }
    
    public static class CodeableConcept {
        @SerializedName("text")
        private String text;
        
        public CodeableConcept() {}
        
        public CodeableConcept(String text) {
            this.text = text;
        }
        
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }
}
