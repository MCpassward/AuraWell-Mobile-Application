package com.finalexam.aurawell.activities;

import com.finalexam.aurawell.R;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.finalexam.aurawell.database.DatabaseHelper;
import com.finalexam.aurawell.database.DatabaseQueryHelper;
import com.finalexam.aurawell.model.User;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvEmail, tvPhone, tvLicense;
    private TextView tvScreeningCount, tvPatientCount, tvReferralCount;
    private MaterialButton btnLogout;
    private ImageView ivProfilePicture, ivEditProfilePicture;
    private LinearLayout llEditName;
    private SharedPreferencesHelper prefsHelper;
    private DatabaseQueryHelper queryHelper;
    private DatabaseHelper databaseHelper;
    private static final int REQUEST_CODE_PICK_IMAGE = 1001;
    private static final int REQUEST_CODE_CAMERA = 1002;
    private static final int REQUEST_CODE_PERMISSIONS = 1003;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefsHelper = new SharedPreferencesHelper(this);
        queryHelper = new DatabaseQueryHelper(this);
        databaseHelper = new DatabaseHelper(this);

        initViews();
        loadUserData();
        loadProfilePicture();
        loadStatistics();
        setupClickListeners();

        // Setup bottom navigation
        com.finalexam.aurawell.utils.BottomNavigationHelper.setupBottomNavigation(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload user data to reflect changes from EditProfileActivity
        loadUserData();
        // Refresh profile picture in bottom navigation when returning to profile
        com.finalexam.aurawell.utils.BottomNavigationHelper.refreshProfilePicture(this);
    }

    private void initViews() {
        tvProfileName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvLicense = findViewById(R.id.tvLicense);
        tvScreeningCount = findViewById(R.id.tvScreeningCount);
        tvPatientCount = findViewById(R.id.tvPatientCount);
        tvReferralCount = findViewById(R.id.tvReferralCount);
        btnLogout = findViewById(R.id.btnLogout);
        ivProfilePicture = findViewById(R.id.ivProfilePicture);
        ivEditProfilePicture = findViewById(R.id.ivEditProfilePicture);
        llEditName = findViewById(R.id.llEditName);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadUserData() {
        try {
            // First, try to get from SharedPreferences
            String name = prefsHelper.getFullName();
            String email = prefsHelper.getEmail();
            String phone = prefsHelper.getPhone();
            String license = prefsHelper.getPractitionerId();

            // If any data is missing, load from database
            int userId = prefsHelper.getUserId();
            if (userId > 0) {
                User user = databaseHelper.getUserById(userId);
                if (user != null) {
                    // Use database values if SharedPreferences values are empty
                    if (name == null || name.isEmpty()) {
                        name = user.getFullName();
                        if (name != null && !name.isEmpty()) {
                            prefsHelper.saveFullName(name);
                        }
                    }

                    if (email == null || email.isEmpty()) {
                        email = user.getEmail();
                        if (email != null && !email.isEmpty()) {
                            prefsHelper.saveEmail(email);
                        }
                    }

                    if (phone == null || phone.isEmpty()) {
                        phone = user.getPhone();
                        if (phone != null && !phone.isEmpty()) {
                            prefsHelper.savePhone(phone);
                        }
                    }

                    if (license == null || license.isEmpty()) {
                        license = user.getChwId();
                        if (license != null && !license.isEmpty()) {
                            prefsHelper.savePractitionerId(license);
                        }
                    }
                }
            }

            // Set values (use fallback only if still empty)
            tvProfileName.setText(name != null && !name.isEmpty() ? name : "CHW User");
            tvEmail.setText(email != null && !email.isEmpty() ? email : "No email");
            tvPhone.setText(phone != null && !phone.isEmpty() ? phone : "No phone");
            tvLicense.setText(license != null && !license.isEmpty() ? license : "No license");

            LogHelper.i("Profile", "User data loaded: " + name + ", " + email);

        } catch (Exception e) {
            LogHelper.e("Profile", "Error loading user data", e);
            // Fallback values
            tvProfileName.setText("CHW User");
            tvEmail.setText("No email");
            tvPhone.setText("No phone");
            tvLicense.setText("No license");
        }
    }

    private void loadStatistics() {
        try {
            // Query database for real counts
            int screeningsCount = queryHelper.getObservationsCount();
            int patientsCount = queryHelper.getPatientsCount();

            // Display counts (fallback to 0 if zero/error)
            tvScreeningCount.setText(String.valueOf(screeningsCount));
            tvPatientCount.setText(String.valueOf(patientsCount));
            tvReferralCount.setText("0"); // Referrals not fully implemented yet

            LogHelper.i("Profile", "Stats loaded: " + screeningsCount + " screenings, " + patientsCount + " patients");

        } catch (Exception e) {
            LogHelper.e("Profile", "Error loading stats", e);
            // Fallback to 0
            tvScreeningCount.setText("0");
            tvPatientCount.setText("0");
            tvReferralCount.setText("0");
        }
    }

    private void setupClickListeners() {
        btnLogout.setOnClickListener(v -> logout());

        // Edit name/profile click listener - Launch Edit Activity
        llEditName.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });

        // Edit profile picture click listeners
        ivProfilePicture.setOnClickListener(v -> showImagePickerDialog());
        ivEditProfilePicture.setOnClickListener(v -> showImagePickerDialog());
    }

    // showEditNameDialog and updateName removed as they are replaced by
    // EditProfileActivity

    private void showImagePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Profile Picture");

        String[] options = { "Take Photo", "Choose from Gallery", "Remove Photo" };
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    openCamera();
                    break;
                case 1:
                    openGallery();
                    break;
                case 2:
                    removeProfilePicture();
                    break;
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void openCamera() {
        // Check camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[] { Manifest.permission.CAMERA },
                    REQUEST_CODE_PERMISSIONS);
            return;
        }

        try {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (intent.resolveActivity(getPackageManager()) != null) {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    imageUri = FileProvider.getUriForFile(this,
                            getPackageName() + ".fileprovider",
                            photoFile);
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    startActivityForResult(intent, REQUEST_CODE_CAMERA);
                }
            }
        } catch (Exception e) {
            LogHelper.e("Profile", "Error opening camera", e);
            com.finalexam.aurawell.utils.ErrorHandler.showInfo(this, "Failed to open camera");
        }
    }

    private void openGallery() {
        // Check storage permission for Android 12 and below
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[] { Manifest.permission.READ_EXTERNAL_STORAGE },
                        REQUEST_CODE_PERMISSIONS);
                return;
            }
        } else {
            // Android 13+ uses READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[] { Manifest.permission.READ_MEDIA_IMAGES },
                        REQUEST_CODE_PERMISSIONS);
                return;
            }
        }

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
    }

    private void removeProfilePicture() {
        // Remove profile picture path from SharedPreferences (both user-specific and
        // generic)
        int userId = prefsHelper.getUserId();
        if (userId > 0) {
            prefsHelper.getSharedPreferences().edit()
                    .remove("profile_picture_path_" + userId)
                    .apply();
        }
        prefsHelper.getSharedPreferences().edit()
                .remove("profile_picture_path")
                .apply();

        // Reset to default icon
        ivProfilePicture.setImageResource(R.drawable.ic_user);
        ivProfilePicture.setColorFilter(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));

        // Update bottom navigation profile icon
        com.finalexam.aurawell.utils.BottomNavigationHelper.refreshProfilePicture(this);

        com.finalexam.aurawell.utils.ErrorHandler.showSuccess(this, "Profile picture removed");
    }

    private File createImageFile() {
        try {
            String imageFileName = "profile_" + System.currentTimeMillis();
            File storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
            File imageFile = File.createTempFile(imageFileName, ".jpg", storageDir);
            return imageFile;
        } catch (IOException e) {
            LogHelper.e("Profile", "Error creating image file", e);
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_CODE_PICK_IMAGE && data != null) {
                Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    saveAndDisplayImage(selectedImage);
                }
            } else if (requestCode == REQUEST_CODE_CAMERA && imageUri != null) {
                saveAndDisplayImage(imageUri);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, retry the action
                // User will need to click again
            } else {
                com.finalexam.aurawell.utils.ErrorHandler.showInfo(this,
                        "Permission denied. Please grant permission to continue.");
            }
        }
    }

    private void saveAndDisplayImage(Uri imageUri) {
        try {
            // Load and resize image
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null)
                inputStream.close();

            if (bitmap != null) {
                // Resize to reasonable size (200x200)
                Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);

                // Save to internal storage
                String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
                File file = new File(getFilesDir(), fileName);
                FileOutputStream fos = new FileOutputStream(file);
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();

                // Save path to SharedPreferences (user-specific)
                String imagePath = file.getAbsolutePath();
                prefsHelper.saveProfilePicturePath(imagePath);

                // Display image
                ivProfilePicture.setImageBitmap(resizedBitmap);
                ivProfilePicture.setColorFilter(null);

                // Update bottom navigation profile icon
                com.finalexam.aurawell.utils.BottomNavigationHelper.refreshProfilePicture(this);

                LogHelper.i("Profile", "Profile picture saved: " + imagePath);
                com.finalexam.aurawell.utils.ErrorHandler.showSuccess(this, "Profile picture updated");
            }
        } catch (Exception e) {
            LogHelper.e("Profile", "Error saving image", e);
            com.finalexam.aurawell.utils.ErrorHandler.showInfo(this, "Failed to save image");
        }
    }

    private void loadProfilePicture() {
        try {
            // Use helper method to get user-specific profile picture path
            String imagePath = prefsHelper.getProfilePicturePath();
            if (imagePath != null && new File(imagePath).exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                if (bitmap != null) {
                    ivProfilePicture.setImageBitmap(bitmap);
                    ivProfilePicture.setColorFilter(null);
                    return;
                }
            }
            // Default icon
            ivProfilePicture.setImageResource(R.drawable.ic_user);
            ivProfilePicture.setColorFilter(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));
        } catch (Exception e) {
            LogHelper.e("Profile", "Error loading profile picture", e);
            ivProfilePicture.setImageResource(R.drawable.ic_user);
            ivProfilePicture.setColorFilter(androidx.core.content.ContextCompat.getColor(this, android.R.color.white));
        }
    }

    private void logout() {
        prefsHelper.clearSession();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (queryHelper != null) {
            queryHelper.close();
        }
    }
}

