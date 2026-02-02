package com.finalexam.aurawell.utils;

import com.finalexam.aurawell.model.Patient;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Simple in-memory repository for demo purposes.
 * This keeps the front-end flows working without a full database layer.
 */
public class PatientRepository {

    private static PatientRepository instance;

    public static synchronized PatientRepository getInstance() {
        if (instance == null) {
            instance = new PatientRepository();
        }
        return instance;
    }

    private final List<Patient> patients = new ArrayList<>();

    private PatientRepository() {
        // Seed a few sample patients so the list & search are not empty
        addPatient("Grace Moyo", 29, "Female", "Zone 4A", "+265 888 123 456");
        addPatient("Tendai Banda", 34, "Male", "Zone 3C", "+265 888 000 789");
        addPatient("Rose Chirwa", 41, "Female", "Zone 2D", "+265 998 456 123");
    }

    public Patient addPatient(String name, int age, String gender, String location, String phone) {
        Patient patient = new Patient(
                UUID.randomUUID().toString(),
                name,
                age,
                gender,
                location,
                phone
        );
        patients.add(0, patient);
        return patient;
    }

    public List<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    public List<Patient> searchPatients(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getPatients();
        }
        String lower = query.toLowerCase();
        List<Patient> result = new ArrayList<>();
        for (Patient patient : patients) {
            if (patient.getName().toLowerCase().contains(lower)
                    || patient.getLocation().toLowerCase().contains(lower)
                    || patient.getPhone().toLowerCase().contains(lower)) {
                result.add(patient);
            }
        }
        return result;
    }
}


