package com.finalexam.aurawell.sync;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.finalexam.aurawell.utils.LogHelper;

import java.util.concurrent.TimeUnit;

/**
 * Sync Manager
 * Manages periodic background sync using WorkManager
 */
public class SyncManager {
    
    private static final String SYNC_WORK_NAME = "fhir_sync_work";
    private static final long SYNC_INTERVAL_HOURS = 24; // Sync every 24 hours
    
    public static void scheduleSyncwork(Context context) {
        try {
            // Define constraints: only sync when connected to network
            Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
            
            // Create periodic work request
            PeriodicWorkRequest syncRequest = new PeriodicWorkRequest.Builder(
                SyncWorker.class,
                SYNC_INTERVAL_HOURS,
                TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build();
            
            // Enqueue work (replace existing if already scheduled)
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                SYNC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            );
            
            LogHelper.i("SyncManager", "Sync work scheduled successfully");
            
        } catch (Exception e) {
            LogHelper.e("SyncManager", "Error scheduling sync work", e);
        }
    }
    
    public static void cancelSyncWork(Context context) {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(SYNC_WORK_NAME);
            LogHelper.i("SyncManager", "Sync work cancelled");
        } catch (Exception e) {
            LogHelper.e("SyncManager", "Error cancelling sync work", e);
        }
    }
    
    public static void triggerImmediateSync(Context context) {
        try {
            // Trigger one-time sync immediately
            androidx.work.OneTimeWorkRequest oneTimeSync = 
                new androidx.work.OneTimeWorkRequest.Builder(SyncWorker.class).build();
            
            WorkManager.getInstance(context).enqueue(oneTimeSync);
            LogHelper.i("SyncManager", "Immediate sync triggered");
            
        } catch (Exception e) {
            LogHelper.e("SyncManager", "Error triggering immediate sync", e);
        }
    }
}
