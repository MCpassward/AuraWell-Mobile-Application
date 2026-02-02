package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

/**
 * FHIR CarePlan resource
 * Represents ongoing support plan for patient with mental health condition
 */
public class FhirCarePlan {
    
    @SerializedName("resourceType")
    private String resourceType = "CarePlan";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("status")
    private String status = "active"; // draft, active, on-hold, revoked, completed
    
    @SerializedName("intent")
    private String intent = "plan";
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("subject")
    private Reference subject; // Reference to Patient
    
    @SerializedName("created")
    private String created; // YYYY-MM-DD
    
    @SerializedName("goal")
    private List<Reference> goal; // References to Goal resources
    
    @SerializedName("activity")
    private List<Activity> activity;
    
    // Constructor
    public FhirCarePlan() {
        this.activity = new ArrayList<>();
    }
    
    public FhirCarePlan(String id, String patientId, String title, String created) {
        this.id = id;
        this.subject = new Reference("Patient/" + patientId);
        this.title = title;
        this.created = created;
        this.activity = new ArrayList<>();
    }
    
    // Add activity to care plan
    public void addActivity(String kind, String code, String status, String schedule, String description) {
        Activity act = new Activity(kind, code, status, schedule, description);
        this.activity.add(act);
    }
    
    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Reference getSubject() { return subject; }
    public void setSubject(Reference subject) { this.subject = subject; }
    public String getCreated() { return created; }
    public void setCreated(String created) { this.created = created; }
    public List<Reference> getGoal() { return goal; }
    public void setGoal(List<Reference> goal) { this.goal = goal; }
    public List<Activity> getActivity() { return activity; }
    public void setActivity(List<Activity> activity) { this.activity = activity; }
    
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
    
    public static class Activity {
        @SerializedName("detail")
        private Detail detail;
        
        public Activity() {}
        
        public Activity(String kind, String code, String status, String schedule, String description) {
            this.detail = new Detail(kind, code, status, schedule, description);
        }
        
        public Detail getDetail() { return detail; }
        public void setDetail(Detail detail) { this.detail = detail; }
    }
    
    public static class Detail {
        @SerializedName("kind")
        private String kind; // Appointment, CommunicationRequest, DeviceRequest, MedicationRequest, NutritionOrder, Task, ServiceRequest, VisionPrescription
        
        @SerializedName("code")
        private CodeableConcept code;
        
        @SerializedName("status")
        private String status; // not-started, scheduled, in-progress, on-hold, completed, cancelled, stopped
        
        @SerializedName("scheduledString")
        private String scheduledString; // e.g., "Weekly follow-up"
        
        @SerializedName("description")
        private String description;
        
        public Detail() {}
        
        public Detail(String kind, String codeText, String status, String scheduledString, String description) {
            this.kind = kind;
            this.code = new CodeableConcept(codeText);
            this.status = status;
            this.scheduledString = scheduledString;
            this.description = description;
        }
        
        public String getKind() { return kind; }
        public void setKind(String kind) { this.kind = kind; }
        public CodeableConcept getCode() { return code; }
        public void setCode(CodeableConcept code) { this.code = code; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getScheduledString() { return scheduledString; }
        public void setScheduledString(String scheduledString) { this.scheduledString = scheduledString; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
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
