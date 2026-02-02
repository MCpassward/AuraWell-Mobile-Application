package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * FHIR Practitioner resource
 * Represents a Community Health Worker (CHW) in the system
 */
public class FhirPractitioner {
    
    @SerializedName("resourceType")
    private String resourceType = "Practitioner";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("active")
    private boolean active = true;
    
    @SerializedName("name")
    private List<Name> name;
    
    @SerializedName("telecom")
    private List<Telecom> telecom;
    
    // Constructor
    public FhirPractitioner() {}
    
    public FhirPractitioner(String id, String familyName,String givenName, String phone) {
        this.id = id;
        this.name = List.of(new Name(familyName, List.of(givenName)));
        if (phone != null && !phone.isEmpty()) {
            this.telecom = List.of(new Telecom("phone", phone));
        }
    }
    
    // Getters and Setters
    public String getResourceType() { return resourceType; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<Name> getName() { return name; }
    public void setName(List<Name> name) { this.name = name; }
    public List<Telecom> getTelecom() { return telecom; }
    public void setTelecom(List<Telecom> telecom) { this.telecom = telecom; }
    
    // Helper method
    public String getFullName() {
        if (name != null && !name.isEmpty()) {
            Name n = name.get(0);
            StringBuilder fullName = new StringBuilder();
            if (n.given != null && !n.given.isEmpty()) {
                fullName.append(String.join(" ", n.given));
            }
            if (n.family != null) {
                if (fullName.length() > 0) fullName.append(" ");
                fullName.append(n.family);
            }
            return fullName.toString();
        }
        return "Unknown";
    }
    
    public String getPhone() {
        if (telecom != null && !telecom.isEmpty()) {
            return telecom.get(0).value;
        }
        return "";
    }
    
    // Nested classes (reuse from Patient)
    public static class Name {
        @SerializedName("family")
        private String family;
        
        @SerializedName("given")
        private List<String> given;
        
        public Name() {}
        
        public Name(String family, List<String> given) {
            this.family = family;
            this.given = given;
        }
        
        public String getFamily() { return family; }
        public void setFamily(String family) { this.family = family; }
        public List<String> getGiven() { return given; }
        public void setGiven(List<String> given) { this.given = given; }
    }
    
    public static class Telecom {
        @SerializedName("system")
        private String system;
        
        @SerializedName("value")
        private String value;
        
        public Telecom() {}
        
        public Telecom(String system, String value) {
            this.system = system;
            this.value = value;
        }
        
        public String getSystem() { return system; }
        public void setSystem(String system) { this.system = system; }
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }
}
