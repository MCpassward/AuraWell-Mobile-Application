package com.finalexam.aurawell.model;

public class ReferralOption {
    private String name;
    private String category;
    private String description;
    private String address;
    private String phone;
    private boolean isEmergency;
    
    public ReferralOption(String name, String category, String description, 
                         String address, String phone, boolean isEmergency) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.address = address;
        this.phone = phone;
        this.isEmergency = isEmergency;
    }
    
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public boolean isEmergency() { return isEmergency; }
}
