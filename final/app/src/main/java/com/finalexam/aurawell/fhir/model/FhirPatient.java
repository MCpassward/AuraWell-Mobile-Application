package com.finalexam.aurawell.fhir.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * FHIR Patient resource
 * Represents a community member receiving mental health screening and support
 */
public class FhirPatient {
    
    @SerializedName("resourceType")
    private String resourceType = "Patient";
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("active")
    private boolean active = true;
    
    @SerializedName("name")
    private List<Name> name;
    
    @SerializedName("gender")
    private String gender; // male, female, other, unknown
    
    @SerializedName("birthDate")
    private String birthDate; // YYYY-MM-DD format
    
    @SerializedName("address")
    private List<Address> address;
    
    @SerializedName("telecom")
    private List<Telecom> telecom;
    
    // Constructor
    public FhirPatient() {}
    
    public FhirPatient(String id, String familyName, String givenName, String gender, String birthDate, String city, String country, String phone) {
        this.id = id;
        this.gender = gender != null ? gender.toLowerCase() : "unknown";
        this.birthDate = birthDate;
        
        // Set name
        this.name = List.of(new Name(familyName, List.of(givenName)));
        
        // Set address
        if (city != null || country != null) {
            this.address = List.of(new Address(city, country));
        }
        
        // Set phone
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
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }
    public List<Address> getAddress() { return address; }
    public void setAddress(List<Address> address) { this.address = address; }
    public List<Telecom> getTelecom() { return telecom; }
    public void setTelecom(List<Telecom> telecom) { this.telecom = telecom; }
    
    // Helper methods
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
    
    public String getCity() {
        if (address != null && !address.isEmpty()) {
            return address.get(0).city;
        }
        return "";
    }
    
    public String getCountry() {
        if (address != null && !address.isEmpty()) {
            return address.get(0).country;
        }
        return "";
    }
    
    public String getPhone() {
        if (telecom != null && !telecom.isEmpty()) {
            return telecom.get(0).value;
        }
        return "";
    }
    
    // Nested classes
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
    
    public static class Address {
        @SerializedName("city")
        private String city;
        
        @SerializedName("country")
        private String country;
        
        public Address() {}
        
        public Address(String city, String country) {
            this.city = city;
            this.country = country;
        }
        
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }
    
    public static class Telecom {
        @SerializedName("system")
        private String system; // phone, email, etc.
        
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
