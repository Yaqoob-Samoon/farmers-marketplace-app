package com.example.farmersmarketplaceapp.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.activities.LoginActivity;
import com.example.farmersmarketplaceapp.models.User;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvRole, tvLocation, tvRatingScore, tvRatingCount;
    private ImageView imgProfile;

    // Buttons
    private MaterialButton btnMyOrders, btnLogout, btnPhoneDisplay, btnEditProfileList;
    private FloatingActionButton btnEditProfile;

    private SessionManager session;

    // For Image Picking
    private Uri selectedImageUri;
    private ImageView imgDialogPreview;

    // Launcher for Gallery
    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (imgDialogPreview != null) {
                        imgDialogPreview.setImageURI(selectedImageUri);
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize Views
        tvName = view.findViewById(R.id.tvProfileName);
        tvRole = view.findViewById(R.id.tvProfileRole);
        tvLocation = view.findViewById(R.id.tvProfileLocation);
        tvRatingScore = view.findViewById(R.id.tvRatingScore);
        tvRatingCount = view.findViewById(R.id.tvRatingCount);
        imgProfile = view.findViewById(R.id.imgProfile);

        btnLogout = view.findViewById(R.id.btnLogout);
        btnMyOrders = view.findViewById(R.id.btnMyOrders);
        btnPhoneDisplay = view.findViewById(R.id.btnPhoneDisplay);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnEditProfileList = view.findViewById(R.id.btnEditProfileList);

        session = new SessionManager(getContext());

        // Basic Setup
        tvName.setText(session.getName());
        if (session.getRole() != null) tvRole.setText(session.getRole().toUpperCase());
        btnPhoneDisplay.setText(session.getPhone());

        // Role Logic
        if ("farmer".equalsIgnoreCase(session.getRole())) {
            btnMyOrders.setText("Manage Sales");
        } else {
            btnMyOrders.setText("Order History");
        }

        fetchProfileData();

        // --- LISTENERS ---
        btnMyOrders.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new OrdersFragment())
                    .addToBackStack(null).commit();
        });

        btnLogout.setOnClickListener(v -> {
            session.logout();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            getActivity().finish();
        });

        // Edit Profile
        View.OnClickListener editListener = v -> showEditDialog();
        btnEditProfile.setOnClickListener(editListener);
        btnEditProfileList.setOnClickListener(editListener);

        return view;
    }

    private void showEditDialog() {
        if (getContext() == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Init Dialog Views
        TextInputEditText etName = dialogView.findViewById(R.id.etEditName);
        TextInputEditText etCity = dialogView.findViewById(R.id.etEditCity);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etEditPhone);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSaveChanges);
        FrameLayout btnPickImage = dialogView.findViewById(R.id.containerImagePicker);
        imgDialogPreview = dialogView.findViewById(R.id.imgEditPreview);

        // Pre-fill data
        etName.setText(tvName.getText().toString());
        etPhone.setText(btnPhoneDisplay.getText().toString());
        if(tvLocation.getText() != null) {
            etCity.setText(tvLocation.getText().toString().replace("Location: ", ""));
        }

        // Show current image
        if(imgProfile.getDrawable() != null) {
            imgDialogPreview.setImageDrawable(imgProfile.getDrawable());
        }

        // 📸 Image Picker
        btnPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // 💾 Save Click
        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newCity = etCity.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(getContext(), "Name and Phone are required", Toast.LENGTH_SHORT).show();
                return;
            }

            updateProfileAPI(newName, newCity, newPhone, dialog);
        });

        dialog.show();
    }

    private void updateProfileAPI(String name, String city, String phone, AlertDialog dialog) {
        // Prepare Text Data
        RequestBody rName = RequestBody.create(MediaType.parse("text/plain"), name);
        RequestBody rCity = RequestBody.create(MediaType.parse("text/plain"), city);
        RequestBody rPhone = RequestBody.create(MediaType.parse("text/plain"), phone);

        // Prepare Image Data (if selected)
        MultipartBody.Part imagePart = null;
        if (selectedImageUri != null) {
            File file = getFileFromUri(selectedImageUri);
            if (file != null) {
                RequestBody rFile = RequestBody.create(MediaType.parse("image/*"), file);

                // ✅ FIXED: Changed "profileImage" to "profile_image" (Snake Case is safer)
                imagePart = MultipartBody.Part.createFormData("profile_image", file.getName(), rFile);
            }
        }

        // Call API
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();

        api.updateProfile(token, rName, rPhone, rCity, imagePart).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), "Profile Updated!", Toast.LENGTH_SHORT).show();

                    session.saveUser(
                            response.body().getId(),
                            response.body().getName(),
                            session.getEmail(),
                            response.body().getRole(),
                            token
                    );

                    fetchProfileData();
                    dialog.dismiss();
                } else {
                    try {
                        String errorMsg = response.errorBody().string();
                        Toast.makeText(getContext(), "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e("PROFILE_UPDATE", "Failed: " + errorMsg);
                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Update Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper to get File from URI
    private File getFileFromUri(Uri uri) {
        try {
            InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
            File file = new File(getContext().getCacheDir(), "upload.jpg");
            OutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Existing Fetch Method
    private void fetchProfileData() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();
        api.getProfile(token).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    tvName.setText(user.getName());
                    btnPhoneDisplay.setText(user.getPhone());
                    tvLocation.setText(user.getCity());
                    tvRatingScore.setText(user.getRating());
                    tvRatingCount.setText(user.getRatingCount() + " Reviews");

                    if (user.getProfileImage() != null && getContext() != null) {
                        String imageUrl = user.getProfileImage();
                        if (!imageUrl.startsWith("http")) {
                            imageUrl = "https://farmers-marketplace-api.onrender.com/" + imageUrl;
                        }
                        Glide.with(getContext()).load(imageUrl).placeholder(R.drawable.ic_launcher_foreground).into(imgProfile);
                    }
                }
            }
            @Override
            public void onFailure(Call<User> call, Throwable t) {}
        });
    }
}