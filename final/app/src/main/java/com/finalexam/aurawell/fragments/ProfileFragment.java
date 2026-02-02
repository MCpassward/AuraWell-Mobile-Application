package com.finalexam.aurawell.fragments;

import com.finalexam.aurawell.R;
import com.finalexam.aurawell.activities.EditProfileActivity;
import com.finalexam.aurawell.activities.LoginActivity;
import com.finalexam.aurawell.database.DatabaseHelper;
import com.finalexam.aurawell.database.DatabaseQueryHelper;
import com.finalexam.aurawell.model.User;
import com.finalexam.aurawell.utils.LogHelper;
import com.finalexam.aurawell.utils.SharedPreferencesHelper;
import com.google.android.material.button.MaterialButton;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvEmail, tvPhone, tvLicense, tvPassword;
    private MaterialButton btnLogout;
    private ImageView ivProfilePicture, ivEditProfilePicture;
    private LinearLayout llEditName;
    private SharedPreferencesHelper prefsHelper;
    private DatabaseHelper databaseHelper;
    private DatabaseQueryHelper queryHelper;
    
    private static final int REQUEST_CODE_CAMERA = 1002;
    private static final int REQUEST_CODE_PERMISSIONS = 1003;
    private Uri imageUri;

    // Use modern ActivityResultLauncher for handling activity results in Fragment
    private ActivityResultLauncher<Intent> editProfileLauncher;
    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Register activity result launchers
        editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadUserData(); // Refresh data after edit
                    com.finalexam.aurawell.utils.ErrorHandler.showSuccess(requireContext(), "Profile updated successfully");
                }
            }
        );

        pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri selectedImage = result.getData().getData();
                    if (selectedImage != null) {
                        saveAndDisplayImage(selectedImage);
                    }
                }
            }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        prefsHelper = new SharedPreferencesHelper(requireContext());
        databaseHelper = new DatabaseHelper(requireContext());
        queryHelper = new DatabaseQueryHelper(requireContext());

        initViews(view);
        loadUserData();
        loadProfilePicture();
        setupClickListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData(); // Reload when returning to tab
    }

    private void initViews(View view) {
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvLicense = view.findViewById(R.id.tvLicense);
        tvPassword = view.findViewById(R.id.tvPassword);
        btnLogout = view.findViewById(R.id.btnLogout);
        ivProfilePicture = view.findViewById(R.id.ivProfilePicture);
        ivEditProfilePicture = view.findViewById(R.id.ivEditProfilePicture);
        llEditName = view.findViewById(R.id.llEditName);
    }

    private void loadUserData() {
        try {
            String name = prefsHelper.getFullName();
            String email = prefsHelper.getEmail();
            String phone = prefsHelper.getPhone();
            String license = prefsHelper.getPractitionerId();
            String password = "Not loaded";

            int userId = prefsHelper.getUserId();
            if (userId > 0) {
                User user = databaseHelper.getUserById(userId);
                if (user != null) {
                    if (name == null || name.isEmpty()) {
                        name = user.getFullName();
                        if (name != null) prefsHelper.saveFullName(name);
                    }
                    if (email == null || email.isEmpty()) {
                        email = user.getEmail();
                        if (email != null) prefsHelper.saveEmail(email);
                    }
                    if (phone == null || phone.isEmpty()) {
                        phone = user.getPhone();
                        if (phone != null) prefsHelper.savePhone(phone);
                    }
                    if (license == null || license.isEmpty()) {
                        license = user.getChwId();
                        if (license != null) prefsHelper.savePractitionerId(license);
                    }
                    // Password comes directly from DB, not prefs
                    password = user.getPassword();
                }
            }

            tvProfileName.setText(name != null && !name.isEmpty() ? name : "CHW User");
            tvEmail.setText(email != null && !email.isEmpty() ? email : "No email");
            tvPhone.setText(phone != null && !phone.isEmpty() ? phone : "No phone");
            tvLicense.setText(license != null && !license.isEmpty() ? license : "No license");
            tvPassword.setText(password != null && !password.isEmpty() ? password : "No password");

        } catch (Exception e) {
            LogHelper.e("Profile", "Error loading user data", e);
        }
    }
    private void setupClickListeners() {
        btnLogout.setOnClickListener(v -> logout());

        llEditName.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            editProfileLauncher.launch(intent);
        });

        ivProfilePicture.setOnClickListener(v -> showImagePickerDialog());
        ivEditProfilePicture.setOnClickListener(v -> showImagePickerDialog());
    }

    private void showImagePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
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
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { Manifest.permission.CAMERA }, REQUEST_CODE_PERMISSIONS);
            return;
        }

        try {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    imageUri = FileProvider.getUriForFile(requireContext(),
                            requireContext().getPackageName() + ".fileprovider",
                            photoFile);
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    startActivityForResult(intent, REQUEST_CODE_CAMERA);
                }
            }
        } catch (Exception e) {
            LogHelper.e("Profile", "Error opening camera", e);
            com.finalexam.aurawell.utils.ErrorHandler.showInfo(requireContext(), "Failed to open camera");
        }
    }

    private void openGallery() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[] { Manifest.permission.READ_EXTERNAL_STORAGE }, REQUEST_CODE_PERMISSIONS);
                return;
            }
        } else {
            if (ContextCompat.checkSelfPermission(requireContext(),
                    Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[] { Manifest.permission.READ_MEDIA_IMAGES }, REQUEST_CODE_PERMISSIONS);
                return;
            }
        }

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }

    private void removeProfilePicture() {
        int userId = prefsHelper.getUserId();
        if (userId > 0) {
            prefsHelper.getSharedPreferences().edit().remove("profile_picture_path_" + userId).apply();
        }
        prefsHelper.getSharedPreferences().edit().remove("profile_picture_path").apply();

        ivProfilePicture.setImageResource(R.drawable.ic_user);
        com.finalexam.aurawell.utils.ErrorHandler.showSuccess(requireContext(), "Profile picture removed");
    }

    private File createImageFile() {
        try {
            String imageFileName = "profile_" + System.currentTimeMillis();
            File storageDir = requireContext().getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
            return File.createTempFile(imageFileName, ".jpg", storageDir);
        } catch (IOException e) {
            LogHelper.e("Profile", "Error creating image file", e);
            return null;
        }
    }
    
    // Fallback for Camera result (StartActivityForResult)
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (resultCode == Activity.RESULT_OK) {
             if (requestCode == REQUEST_CODE_CAMERA && imageUri != null) {
                saveAndDisplayImage(imageUri);
            }
        }
    }

    private void saveAndDisplayImage(Uri imageUri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();

            if (bitmap != null) {
                Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
                String fileName = "profile_" + System.currentTimeMillis() + ".jpg";
                File file = new File(requireContext().getFilesDir(), fileName);
                FileOutputStream fos = new FileOutputStream(file);
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();

                String imagePath = file.getAbsolutePath();
                prefsHelper.saveProfilePicturePath(imagePath);

                ivProfilePicture.setImageBitmap(resizedBitmap);
                com.finalexam.aurawell.utils.ErrorHandler.showSuccess(requireContext(), "Profile picture updated");
            }
        } catch (Exception e) {
            LogHelper.e("Profile", "Error saving image", e);
        }
    }

    private void loadProfilePicture() {
        try {
            String imagePath = prefsHelper.getProfilePicturePath();
            if (imagePath != null && new File(imagePath).exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                if (bitmap != null) {
                    ivProfilePicture.setImageBitmap(bitmap);
                    return;
                }
            }
            ivProfilePicture.setImageResource(R.drawable.ic_user);
        } catch (Exception e) {
            LogHelper.e("Profile", "Error loading profile picture", e);
        }
    }

    private void logout() {
        prefsHelper.clearSession();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (queryHelper != null) queryHelper.close();
    }
}
