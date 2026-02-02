package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

/**
 * FHIR QuestionnaireResponse resource
 * Contains PHQ-9 screening responses
 */
public class FhirQuestionnaireResponse {
    
    @SerializedName("resourceType")
    private String resourceType = "QuestionnaireResponse";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("questionnaire")
    private String questionnaire = "Questionnaire/phq9";
    
    @SerializedName("status")
    private String status = "completed";
    
    @SerializedName("subject")
    private Reference subject; // Reference to Patient
    
    @SerializedName("author")
   private Reference author; // Reference to Practitioner
    
    @SerializedName("authored")
    private String authored; // ISO 8601 datetime
    
    @SerializedName("item")
    private List<Item> item;
    
    // Constructor
    public FhirQuestionnaireResponse() {
        this.item = new ArrayList<>();
    }
    
    public FhirQuestionnaireResponse(String id, String patientId, String practitionerId, String authored) {
        this.id = id;
        this.subject = new Reference("Patient/" + patientId);
        this.author = new Reference("Practitioner/" + practitionerId);
        this.authored = authored;
        this.item = new ArrayList<>();
    }
    
    // Add question response
    public void addItem(String linkId, String questionText, int answerValue) {
        Item responseItem = new Item(linkId, questionText, answerValue);
        this.item.add(responseItem);
    }
    
    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getQuestionnaire() { return questionnaire; }
    public void setQuestionnaire(String questionnaire) { this.questionnaire = questionnaire; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Reference getSubject() { return subject; }
    public void setSubject(Reference subject) { this.subject = subject; }
    public Reference getAuthor() { return author; }
    public void setAuthor(Reference author) { this.author = author; }
    public String getAuthored() { return authored; }
    public void setAuthored(String authored) { this.authored = authored; }
    public List<Item> getItem() { return item; }
    public void setItem(List<Item> item) { this.item = item; }
    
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
    
    public static class Item {
        @SerializedName("linkId")
        private String linkId;
        
        @SerializedName("text")
        private String text;
        
        @SerializedName("answer")
        private List<Answer> answer;
        
        public Item() {}
        
        public Item(String linkId, String text, int value) {
            this.linkId = linkId;
            this.text = text;
            this.answer = List.of(new Answer(value));
        }
        
        public String getLinkId() { return linkId; }
        public void setLinkId(String linkId) { this.linkId = linkId; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public List<Answer> getAnswer() { return answer; }
        public void setAnswer(List<Answer> answer) { this.answer = answer; }
    }
    
    public static class Answer {
        @SerializedName("valueInteger")
        private int valueInteger;
        
        public Answer() {}
        
        public Answer(int valueInteger) {
            this.valueInteger = valueInteger;
        }
        
        public int getValueInteger() { return valueInteger; }
        public void setValueInteger(int valueInteger) { this.valueInteger = valueInteger; }
    }
}
