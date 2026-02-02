package com.finalexam.aurawell.utils;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

import com.finalexam.aurawell.activities.DashboardActivity;
import com.finalexam.aurawell.activities.PatientListActivity;
import com.finalexam.aurawell.activities.ProfileActivity;
import com.finalexam.aurawell.activities.ResourcesActivity;
import com.finalexam.aurawell.R;

import java.io.File;

public class BottomNavigationHelper {
    
    public static void setupBottomNavigation(Activity activity) {
        try {
            View navHome = activity.findViewById(R.id.btnNavHome);
            View navPatients = activity.findViewById(R.id.btnNavPatients);
            View navLearn = activity.findViewById(R.id.btnNavLearn);
            View navProfile = activity.findViewById(R.id.btnNavProfile);
            
            // Reset all navigation items
            resetNavigationItem(activity, navHome, R.id.ivNavHome, R.id.tvNavHome, false);
            resetNavigationItem(activity, navPatients, R.id.ivNavPatients, R.id.tvNavPatients, false);
            resetNavigationItem(activity, navLearn, R.id.ivNavLearn, R.id.tvNavLearn, false);
            resetNavigationItem(activity, navProfile, R.id.ivNavProfile, R.id.tvNavProfile, false);
            
            // Load profile picture for bottom navigation
            loadProfilePicture(activity, navProfile);
            
            // Set active state based on current activity
            if (activity instanceof DashboardActivity) {
                setActiveNavigationItem(activity, navHome, R.id.ivNavHome, R.id.tvNavHome);
            } else if (activity instanceof PatientListActivity) {
                setActiveNavigationItem(activity, navPatients, R.id.ivNavPatients, R.id.tvNavPatients);
            } else if (activity instanceof ResourcesActivity) {
                setActiveNavigationItem(activity, navLearn, R.id.ivNavLearn, R.id.tvNavLearn);
            } else if (activity instanceof ProfileActivity) {
                setActiveNavigationItem(activity, navProfile, R.id.ivNavProfile, R.id.tvNavProfile);
            }
            
            if (navHome != null) {
                navHome.setOnClickListener(v -> {
                    if (!(activity instanceof DashboardActivity)) {
                        Intent intent = new Intent(activity, DashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        activity.startActivity(intent);
                        activity.finish();
                    }
                });
            }
            
            if (navPatients != null) {
                navPatients.setOnClickListener(v -> {
                    if (!(activity instanceof PatientListActivity)) {
                        Intent intent = new Intent(activity, PatientListActivity.class);
                        activity.startActivity(intent);
                    }
                });
            }
            
            if (navLearn != null) {
                navLearn.setOnClickListener(v -> {
                    if (!(activity instanceof ResourcesActivity)) {
                        Intent intent = new Intent(activity, ResourcesActivity.class);
                        activity.startActivity(intent);
                    }
                });
            }
            
            if (navProfile != null) {
                navProfile.setOnClickListener(v -> {
                    if (!(activity instanceof ProfileActivity)) {
                        Intent intent = new Intent(activity, ProfileActivity.class);
                        activity.startActivity(intent);
                    }
                });
            }
        } catch (Exception e) {
            LogHelper.e("BottomNav", "Error setting up bottom navigation", e);
        }
    }
    
    private static void setActiveNavigationItem(Activity activity, View navView, int iconId, int textId) {
        if (navView != null) {
            ImageView icon = navView.findViewById(iconId);
            TextView text = navView.findViewById(textId);
            
            if (icon != null) {
                // Only apply color filter if it's not a profile picture (bitmap)
                // Check if the drawable is a bitmap (profile picture) or a resource (default icon)
                if (icon.getDrawable() instanceof android.graphics.drawable.BitmapDrawable) {
                    // It's a profile picture, don't apply color filter
                    // But we can add a subtle border or indicator for active state
                } else {
                    // It's the default icon, apply color filter
                    icon.setColorFilter(ContextCompat.getColor(activity, R.color.primary_green));
                }
            }
            if (text != null) {
                text.setTextColor(ContextCompat.getColor(activity, R.color.primary_green));
            }
        }
    }
    
    private static void resetNavigationItem(Activity activity, View navView, int iconId, int textId, boolean isActive) {
        if (navView != null) {
            ImageView icon = navView.findViewById(iconId);
            TextView text = navView.findViewById(textId);
            
            if (icon != null) {
                icon.setColorFilter(ContextCompat.getColor(activity, 
                    isActive ? R.color.primary_green : R.color.primary_blue));
            }
            if (text != null) {
                text.setTextColor(ContextCompat.getColor(activity, 
                    isActive ? R.color.primary_green : R.color.primary_blue));
            }
        }
    }
    
    /**
     * Load and display profile picture in bottom navigation
     */
    private static void loadProfilePicture(Activity activity, View navProfile) {
        if (navProfile == null) return;
        
        try {
            ImageView profileIcon = navProfile.findViewById(R.id.ivNavProfile);
            if (profileIcon == null) return;
            
                    SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(activity);
                    String imagePath = prefsHelper.getProfilePicturePath();
            
            LogHelper.i("BottomNav", "Loading profile picture. Path: " + imagePath);
            
            File imageFile = imagePath != null ? new File(imagePath) : null;
            if (imageFile != null && imageFile.exists() && imageFile.canRead()) {
                LogHelper.i("BottomNav", "Image file exists and is readable. Size: " + imageFile.length() + " bytes");
                
                // Load profile picture
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = false;
                options.inSampleSize = 1;
                
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath, options);
                if (bitmap != null) {
                    LogHelper.i("BottomNav", "Bitmap loaded successfully. Size: " + bitmap.getWidth() + "x" + bitmap.getHeight());
                    
                    // Convert dp to pixels (20dp)
                    float density = activity.getResources().getDisplayMetrics().density;
                    int sizeInPixels = (int) (20 * density);
                    
                    // Create circular bitmap
                    Bitmap circularBitmap = createCircularBitmap(bitmap, sizeInPixels);
                    if (circularBitmap != null) {
                        // Clear any existing drawable and tint before setting bitmap
                        profileIcon.setImageDrawable(null);
                        profileIcon.setImageResource(0); // Clear src resource
                        profileIcon.setImageBitmap(circularBitmap);
                        profileIcon.setColorFilter(null); // Remove tint when showing actual image
                        profileIcon.setImageTintList(null); // Remove any tint list
                        profileIcon.clearColorFilter(); // Clear any color filter
                        profileIcon.invalidate(); // Force redraw
                        LogHelper.i("BottomNav", "Profile picture displayed successfully");
                        return;
                    } else {
                        LogHelper.w("BottomNav", "Failed to create circular bitmap");
                    }
                } else {
                    LogHelper.w("BottomNav", "Failed to decode bitmap from path: " + imagePath);
                }
            } else {
                if (imageFile == null) {
                    LogHelper.w("BottomNav", "Image path is null");
                } else if (!imageFile.exists()) {
                    LogHelper.w("BottomNav", "Image file doesn't exist: " + imagePath);
                } else if (!imageFile.canRead()) {
                    LogHelper.w("BottomNav", "Image file cannot be read: " + imagePath);
                }
            }
            
            // Default icon - apply tint based on active state
            profileIcon.setImageResource(R.drawable.ic_user);
            boolean isActive = activity instanceof ProfileActivity;
            profileIcon.setColorFilter(ContextCompat.getColor(activity, 
                isActive ? R.color.primary_green : R.color.primary_blue));
            
        } catch (Exception e) {
            LogHelper.e("BottomNav", "Error loading profile picture", e);
            // Fallback to default icon
            ImageView profileIcon = navProfile.findViewById(R.id.ivNavProfile);
            if (profileIcon != null) {
                profileIcon.setImageResource(R.drawable.ic_user);
                boolean isActive = activity instanceof ProfileActivity;
                profileIcon.setColorFilter(ContextCompat.getColor(activity, 
                    isActive ? R.color.primary_green : R.color.primary_blue));
            }
        }
    }
    
    /**
     * Create a circular bitmap from the given bitmap
     */
    private static Bitmap createCircularBitmap(Bitmap bitmap, int size) {
        try {
            if (bitmap == null) return null;
            
            // Scale bitmap to desired size
            Bitmap scaledBitmap = Bitmap.createScaledBitmap(bitmap, size, size, true);
            
            // Create circular bitmap with transparent background
            Bitmap circularBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(circularBitmap);
            
            // Create a circular path
            android.graphics.Path path = new android.graphics.Path();
            path.addCircle(size / 2f, size / 2f, size / 2f, android.graphics.Path.Direction.CW);
            
            // Clip to circle
            canvas.clipPath(path);
            
            // Draw the scaled bitmap
            canvas.drawBitmap(scaledBitmap, 0, 0, null);
            
            return circularBitmap;
        } catch (Exception e) {
            LogHelper.e("BottomNav", "Error creating circular bitmap", e);
            // Return scaled bitmap if circular creation fails
            try {
                return Bitmap.createScaledBitmap(bitmap, size, size, true);
            } catch (Exception e2) {
                return bitmap;
            }
        }
    }
    
    /**
     * Refresh profile picture in bottom navigation (call this after updating profile picture)
     */
    public static void refreshProfilePicture(Activity activity) {
        try {
            View navProfile = activity.findViewById(R.id.btnNavProfile);
            if (navProfile != null) {
                loadProfilePicture(activity, navProfile);
            }
        } catch (Exception e) {
            LogHelper.e("BottomNav", "Error refreshing profile picture", e);
        }
    }
}
