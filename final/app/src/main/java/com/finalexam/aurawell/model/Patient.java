package com.finalexam.aurawell.model;

public class Patient {

    private final String id;
    private String name;
    private int age;
    private String gender;
    private String location;
    private String phone;

    public Patient(String id, String name, int age, String gender, String location, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.location = location;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getLocation() {
        return location;
    }

    public String getPhone() {
        return phone;
    }
}


