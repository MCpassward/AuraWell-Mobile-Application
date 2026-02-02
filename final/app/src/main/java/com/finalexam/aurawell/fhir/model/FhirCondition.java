package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;

/**
 * FHIR Condition resource
 * Generated when PHQ-9 score >= 10 (indicates moderate to severe depression)
 */
public class FhirCondition {
    
    @SerializedName("resourceType")
    private String resourceType = "Condition";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("subject")
    private Reference subject; // Reference to Patient
    
    @SerializedName("code")
    private CodeableConcept code;
    
    @SerializedName("verificationStatus")
    private CodeableConcept verificationStatus;
    
    @SerializedName("severity")
    private CodeableConcept severity;
    
    @SerializedName("recordedDate")
    private String recordedDate; // YYYY-MM-DD
    
    // Constructor
    public FhirCondition() {}
    
    public FhirCondition(String id, String patientId, int phq9Score, String recordedDate) {
        this.id = id;
        this.subject = new Reference("Patient/" + patientId);
        this.verificationStatus = new CodeableConcept("confirmed");
        this.recordedDate = recordedDate;
        
        // Determine severity based on PHQ-9 score
        // 10-14: Moderate, 15-19: Moderately Severe, 20-27: Severe
        if (phq9Score >= 20) {
            this.code = new CodeableConcept("Severe depression");
            this.severity = new CodeableConcept("severe");
        } else if (phq9Score >= 15) {
            this.code = new CodeableConcept("Moderately severe depression");
            this.severity = new CodeableConcept("moderately severe");
        } else if (phq9Score >= 10) {
            this.code = new CodeableConcept("Moderate depression");
            this.severity = new CodeableConcept("moderate");
        } else {
            // Shouldn't create Condition for score < 10, but handle it
            this.code = new CodeableConcept("Mild depression");
            this.severity = new CodeableConcept("mild");
        }
    }
    
    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Reference getSubject() { return subject; }
    public void setSubject(Reference subject) { this.subject = subject; }
    public CodeableConcept getCode() { return code; }
    public void setCode(CodeableConcept code) { this.code = code; }
    public CodeableConcept getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(CodeableConcept verificationStatus) { this.verificationStatus = verificationStatus; }
    public CodeableConcept getSeverity() { return severity; }
    public void setSeverity(CodeableConcept severity) { this.severity = severity; }
    public String getRecordedDate() { return recordedDate; }
    public void setRecordedDate(String recordedDate) { this.recordedDate = recordedDate; }
    
    // Nested classes
    public static class Reference {
        @SerializedName("reference")
        private String reference;
        
        public Reference() {}
        
        public Reference(String reference) {
            this.reference = reference;
        }
        
        public String getReference() { return reference; }
        public void setReference(String reference) { this.reference= reference; }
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
