package com.example.farmersmarketplaceapp.activities;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.FileUtils;

import java.io.File;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etPhone, etPass, etCity;
    AutoCompleteTextView etProvince;
    RadioGroup radioGroup;
    RadioButton rbFarmer;
    Button btnRegister;
    ImageView imgProfile;

    ApiService apiService;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Bind Views
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhoneReg);
        etPass = findViewById(R.id.etPassReg);
        etCity = findViewById(R.id.etCity);
        etProvince = findViewById(R.id.etProvince);
        imgProfile = findViewById(R.id.imgProfile);
        radioGroup = findViewById(R.id.radioGroupRole);
        rbFarmer = findViewById(R.id.rbFarmer);
        btnRegister = findViewById(R.id.btnRegister);

        // Setup Province List
        String[] provinces = {"Punjab", "Sindh", "Khyber Pakhtunkhwa", "Balochistan", "Islamabad", "Gilgit-Baltistan", "Azad Kashmir"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, provinces);
        etProvince.setAdapter(adapter);
        etProvince.setText(provinces[0], false);

        apiService = ApiClient.getClient().create(ApiService.class);

        // Open Gallery on Image Click
        imgProfile.setOnClickListener(v -> openGallery());

        // Register Button
        btnRegister.setOnClickListener(v -> registerUser());
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    imgProfile.setImageURI(selectedImageUri); // Show selected image in the circle
                }
            }
    );

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String pass = etPass.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String province = etProvince.getText().toString().trim();
        String role = rbFarmer.isChecked() ? "farmer" : "buyer";

        if (name.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create Multipart Body Parts
        RequestBody namePart = RequestBody.create(MediaType.parse("text/plain"), name);
        RequestBody phonePart = RequestBody.create(MediaType.parse("text/plain"), phone);
        RequestBody passPart = RequestBody.create(MediaType.parse("text/plain"), pass);
        RequestBody cityPart = RequestBody.create(MediaType.parse("text/plain"), city);
        RequestBody provincePart = RequestBody.create(MediaType.parse("text/plain"), province);
        RequestBody rolePart = RequestBody.create(MediaType.parse("text/plain"), role);

        MultipartBody.Part imagePart = null;

        if (selectedImageUri != null) {
            File file = FileUtils.getFile(this, selectedImageUri);
            if (file != null) {
                // "profile_image" MUST MATCH Backend upload.single('profile_image')
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                imagePart = MultipartBody.Part.createFormData("profile_image", file.getName(), requestFile);
            }
        }

        // Call API
        apiService.registerUserMultipart(namePart, phonePart, passPart, rolePart, provincePart, cityPart, imagePart)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(RegisterActivity.this, "Registration Successful!", Toast.LENGTH_LONG).show();
                            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                            finish();
                        } else {
                            Toast.makeText(RegisterActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(RegisterActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                        Log.e("RegisterError", t.getMessage());
                    }
                });
    }
}