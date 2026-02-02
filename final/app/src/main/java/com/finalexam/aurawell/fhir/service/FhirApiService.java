package com.finalexam.aurawell.fhir.service;

import com.finalexam.aurawell.fhir.model.*;
import retrofit2.Call;
import retrofit2.http.*;

/**
 * Retrofit API interface for FHIR server communication
 * Defines REST endpoints for FHIR resources
 */
public interface FhirApiService {
    
    // Patient endpoints
    @POST("Patient")
    Call<FhirPatient> createPatient(@Body FhirPatient patient);
    
    @GET("Patient/{id}")
    Call<FhirPatient> getPatient(@Path("id") String id);
    
    @PUT("Patient/{id}")
    Call<FhirPatient> updatePatient(@Path("id") String id, @Body FhirPatient patient);
    
    @GET("Patient")
    Call<FhirSearchResult<FhirPatient>> searchPatients(@QueryMap java.util.Map<String, String> params);
    
    // Practitioner endpoints
    @POST("Practitioner")
    Call<FhirPractitioner> createPractitioner(@Body FhirPractitioner practitioner);
    
    @GET("Practitioner/{id}")
    Call<FhirPractitioner> getPractitioner(@Path("id") String id);
    
    // QuestionnaireResponse endpoints
    @POST("QuestionnaireResponse")
    Call<FhirQuestionnaireResponse> createQuestionnaireResponse(@Body FhirQuestionnaireResponse response);
    
    @GET("QuestionnaireResponse/{id}")
    Call<FhirQuestionnaireResponse> getQuestionnaireResponse(@Path("id") String id);
    
    @GET("QuestionnaireResponse")
    Call<FhirSearchResult<FhirQuestionnaireResponse>> searchQuestionnaireResponses(@QueryMap java.util.Map<String, String> params);
    
    // Observation endpoints
    @POST("Observation")
    Call<FhirObservation> createObservation(@Body FhirObservation observation);
    
    @GET("Observation/{id}")
    Call<FhirObservation> getObservation(@Path("id") String id);
    
    // Condition endpoints
    @POST("Condition")
    Call<FhirCondition> createCondition(@Body FhirCondition condition);
    
    @GET("Condition/{id}")
    Call<FhirCondition> getCondition(@Path("id") String id);
    
    @GET("Condition")
    Call<FhirSearchResult<FhirCondition>> searchConditions(@QueryMap java.util.Map<String, String> params);
    
    // ServiceRequest endpoints
    @POST("ServiceRequest")
    Call<FhirServiceRequest> createServiceRequest(@Body FhirServiceRequest serviceRequest);
    
    @GET("ServiceRequest/{id}")
    Call<FhirServiceRequest> getServiceRequest(@Path("id") String id);
    
    @GET("ServiceRequest")
    Call<FhirSearchResult<FhirServiceRequest>> searchServiceRequests(@QueryMap java.util.Map<String, String> params);
    
    // CarePlan endpoints
    @POST("CarePlan")
    Call<FhirCarePlan> createCarePlan(@Body FhirCarePlan carePlan);
    
    @GET("CarePlan/{id}")
    Call<FhirCarePlan> getCarePlan(@Path("id") String id);
    
    // Generic search result for FHIR bundles
    class FhirSearchResult<T> {
        public String resourceType;
        public java.util.List<BundleEntry<T>> entry;
        
        public static class BundleEntry<T> {
            public T resource;
        }
    }
}
