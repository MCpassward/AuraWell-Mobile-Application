package com.finalexam.aurawell.fhir.service;

import com.finalexam.aurawell.utils.LogHelper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

/**
 * FHIR Client singleton
 * Provides configured Retrofit client for FHIR server communication
 */
public class FhirClient {
    
    private static FhirClient instance;
    private final FhirApiService apiService;
    private String baseUrl = "http://10.0.2.2:8080/fhir/"; // Default for Android emulator localhost
    
    private FhirClient() {
        // HTTP logging interceptor
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(message ->
                LogHelper.d("FhirClient", message));
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        // OkHttp client with timeout
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .build();
        
        // Gson converter
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();
        
        // Retrofit instance
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        
        apiService = retrofit.create(FhirApiService.class);
        
        LogHelper.i("FhirClient", "FHIR Client initialized with base URL: " + baseUrl);
    }
    
    public static synchronized FhirClient getInstance() {
        if (instance == null) {
            instance = new FhirClient();
        }
        return instance;
    }
    
    public FhirApiService getApiService() {
        return apiService;
    }
    
    /**
     * Update FHIR server base URL (can be called from settings)
     */
    public void setBaseUrl(String newBaseUrl) {
        if (newBaseUrl != null && !newBaseUrl.equals(this.baseUrl)) {
            this.baseUrl = newBaseUrl;
            // Force re-initialization
            instance = null;
            getInstance();
            LogHelper.i("FhirClient", "FHIR base URL updated to: " + newBaseUrl);
        }
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
}
