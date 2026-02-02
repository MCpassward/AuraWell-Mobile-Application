package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;

/**
 * FHIR ServiceRequest resource
 * Represents a referral to a mental health specialist
 */
public class FhirServiceRequest {
    
    @SerializedName("resourceType")
    private String resourceType = "ServiceRequest";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("status")
    private String status = "active"; // active, completed, cancelled
    
    @SerializedName("intent")
    private String intent = "order";
    
    @SerializedName("subject")
    private Reference subject; // Reference to Patient
    
    @SerializedName("code")
    private CodeableConcept code;
    
    @SerializedName("authoredOn")
    private String authoredOn; // YYYY-MM-DD
    
    @SerializedName("requester")
    private Reference requester; // Reference to Practitioner (CHW)
    
    // Additional fields for better referral tracking
    @SerializedName("priority")
    private String priority; // routine, urgent, asap, stat
    
    @SerializedName("note")
    private String note; // Additional notes
    
    // Constructor
    public FhirServiceRequest() {}
    
    public FhirServiceRequest(String id, String patientId, String practitionerId, String serviceDescription, String authoredOn, String priority, String note) {
        this.id = id;
        this.subject = new Reference("Patient/" + patientId);
        this.requester = new Reference("Practitioner/" + practitionerId);
        this.code = new CodeableConcept(serviceDescription);
        this.authoredOn = authoredOn;
        this.priority = priority != null ? priority.toLowerCase() : "routine";
        this.note = note;
    }
    
    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }
    public Reference getSubject() { return subject; }
    public void setSubject(Reference subject) { this.subject = subject; }
    public CodeableConcept getCode() { return code; }
    public void setCode(CodeableConcept code) { this.code = code; }
    public String getAuthoredOn() { return authoredOn; }
    public void setAuthoredOn(String authoredOn) { this.authoredOn = authoredOn; }
    public Reference getRequester() { return requester; }
    public void setRequester(Reference requester) { this.requester = requester; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    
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
