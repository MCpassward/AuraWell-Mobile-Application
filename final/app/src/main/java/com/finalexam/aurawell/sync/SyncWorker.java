package com.finalexam.aurawell.sync;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.finalexam.aurawell.database.FhirDatabaseHelper;
import com.finalexam.aurawell.utils.LogHelper;

import android.database.Cursor;

/**
 * Sync Worker
 * Background sync using WorkManager to sync local data with FHIR server
 */
public class SyncWorker extends Worker {
    
    private FhirDatabaseHelper dbHelper;
    
    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        dbHelper = new FhirDatabaseHelper(context);
    }
    
    @NonNull
    @Override
    public Result doWork() {
        try {
            LogHelper.i("SyncWorker", "Starting sync...");
            
            // Get unsynced items from sync queue
            int syncedCount = syncQueuedItems();
            
            LogHelper.i("SyncWorker", "Sync completed: " + syncedCount + " items synced");
            return Result.success();
            
        } catch (Exception e) {
            LogHelper.e("SyncWorker", "Sync failed", e);
            return Result.retry();
        }
    }
    
    private int syncQueuedItems() {
        int count = 0;
        
        try {
            Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + FhirDatabaseHelper.TABLE_SYNC_QUEUE + 
                " ORDER BY " + FhirDatabaseHelper.COL_CREATED_AT + " ASC LIMIT 50", null);
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int idIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_ID);
                    int typeIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_RESOURCE_TYPE);
                    int fhirIdIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_FHIR_ID);
                    int operationIndex = cursor.getColumnIndex(FhirDatabaseHelper.COL_OPERATION);
                    
                    if (idIndex >= 0 && typeIndex >= 0) {
                        int id = cursor.getInt(idIndex);
                        String resourceType = cursor.getString(typeIndex);
                        String fhirId = fhirIdIndex >= 0 ? cursor.getString(fhirIdIndex) : "";
                        String operation = operationIndex >= 0 ? cursor.getString(operationIndex) : "create";
                        
                        // In production, would sync to FHIR server here
                        // For now, just mark as synced after successful processing
                        boolean synced = simulateSyncToServer(resourceType, fhirId, operation);
                        
                        if (synced) {
                            // Remove from sync queue
                            dbHelper.getWritableDatabase().delete(
                                FhirDatabaseHelper.TABLE_SYNC_QUEUE,
                                FhirDatabaseHelper.COL_ID + " = ?",
                                new String[]{String.valueOf(id)}
                            );
                            count++;
                        }
                    }
                }
                cursor.close();
            }
            
        } catch (Exception e) {
            LogHelper.e("SyncWorker", "Error syncing items", e);
        }
        
        return count;
    }
    
    private boolean simulateSyncToServer(String resourceType, String fhirId, String operation) {
        // In production: Send HTTP request to FHIR server using FhirClient
        // For offline demo: Always return true
        LogHelper.i("SyncWorker", "Simulated sync: " + operation + " " + resourceType + "/" + fhirId);
        return true;
    }
}
