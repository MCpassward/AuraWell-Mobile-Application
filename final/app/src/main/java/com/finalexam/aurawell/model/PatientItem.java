package com.finalexam.aurawell.model;

/**
 * Patient Item Model for RecyclerView display
 */
public class PatientItem {
    
    private String fhirId;
    private String name;
    private String gender;
    private String birthDate;
    private String city;
    private String phone;
    
    // Helper for age calc
    
    public int getAge() {
        return calculateAge(this.birthDate);
    }

    public static int calculateAge(String birthDate) {
        if (birthDate == null || birthDate.isEmpty()) return 0;
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date birth = sdf.parse(birthDate);
            java.util.Calendar dob = java.util.Calendar.getInstance();
            dob.setTime(birth);
            java.util.Calendar today = java.util.Calendar.getInstance();
            
            int age = today.get(java.util.Calendar.YEAR) - dob.get(java.util.Calendar.YEAR);
            if (today.get(java.util.Calendar.DAY_OF_YEAR) < dob.get(java.util.Calendar.DAY_OF_YEAR)) {
                age--;
            }
            // Ensure we don't return negative age
            return Math.max(0, age);
        } catch (Exception e) {
            return 0;
        }
    }
    
    public PatientItem(String fhirId, String name, String gender, String birthDate, String city, String phone) {
        this.fhirId = fhirId;
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.city = city;
        this.phone = phone;
    }
    
    public String getFhirId() {
        return fhirId;
    }
    
    public String getName() {
        return name;
    }
    
    public String getGender() {
        return gender;
    }
    
    public String getBirthDate() {
        return birthDate;
    }
    
    public String getCity() {
        return city;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public String getDisplayInfo() {
        StringBuilder sb = new StringBuilder();
        int age = getAge();
        if (age > 0) {
            sb.append(age).append(" yrs");
        }
        
        if (gender != null && !gender.isEmpty()) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(gender.substring(0, 1).toUpperCase()).append(gender.substring(1));
        }
        if (city != null && !city.isEmpty()) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(city);
        }
        return sb.toString();
    }
}
