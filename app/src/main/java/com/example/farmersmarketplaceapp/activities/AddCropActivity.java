package com.example.farmersmarketplaceapp.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.models.Listing;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCropActivity extends AppCompatActivity {

    private MaterialCardView cardImagePicker;
    private ImageView imgPreview;
    private LinearLayout layoutImagePlaceholder;

    // Form Fields
    private EditText etPrice, etQty, etOtherTitle, etCity;
    private TextInputLayout layoutOtherCrop;
    private MaterialButton btnPost, btnPlus, btnMinus;
    private RecyclerView recyclerCrops;
    private FrameLayout loadingOverlay;

    private Uri selectedImageUri = null;
    private SessionManager sessionManager;
    private boolean isEditMode = false;
    private Listing existingListing = null;

    private final List<String> cropNames = Arrays.asList(
            "Wheat", "Rice", "Cotton", "Sugarcane", "Corn",
            "Potato", "Tomato", "Onion", "Mango", "Orange", "Apple", "Other"
    );
    private String selectedCrop = "";

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    showImagePreview();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_crop);

        sessionManager = new SessionManager(this);
        initializeViews();
        setupCropRecycler();
        setupQuantityLogic();

        isEditMode = getIntent().getBooleanExtra("isEditMode", false);
        existingListing = (Listing) getIntent().getSerializableExtra("listing_data");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // ✅ CRITICAL FIX: Disable default Title so Custom Sticker Layout shows
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false); // <--- THIS LINE FIXES IT
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        if (isEditMode && existingListing != null) {
            preFillData();
        }

        cardImagePicker.setOnClickListener(v -> openGallery());
        btnPost.setOnClickListener(v -> validateAndPost());
    }

    private void initializeViews() {
        cardImagePicker = findViewById(R.id.cardImagePicker);
        imgPreview = findViewById(R.id.imgPreview);
        layoutImagePlaceholder = findViewById(R.id.layoutImagePlaceholder);

        etOtherTitle = findViewById(R.id.etOtherTitle);
        layoutOtherCrop = findViewById(R.id.layoutOtherCrop);
        etPrice = findViewById(R.id.etPrice);
        etQty = findViewById(R.id.etQty);
        etCity = findViewById(R.id.etCity);

        recyclerCrops = findViewById(R.id.recyclerCrops);
        btnPost = findViewById(R.id.btnPostCrop);
        btnPlus = findViewById(R.id.btnPlus);
        btnMinus = findViewById(R.id.btnMinus);
        loadingOverlay = findViewById(R.id.loadingOverlay);
    }

    private void setupCropRecycler() {
        recyclerCrops.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        CropAdapter adapter = new CropAdapter(cropNames, name -> {
            selectedCrop = name;
            if (name.equals("Other")) {
                layoutOtherCrop.setVisibility(View.VISIBLE);
                etOtherTitle.requestFocus();
            } else {
                layoutOtherCrop.setVisibility(View.GONE);
                etOtherTitle.setText("");
            }
        });
        recyclerCrops.setAdapter(adapter);
    }

    private void setupQuantityLogic() {
        btnPlus.setOnClickListener(v -> {
            int current = getInt(etQty);
            etQty.setText(String.valueOf(current + 1));
        });

        btnMinus.setOnClickListener(v -> {
            int current = getInt(etQty);
            if (current > 1) etQty.setText(String.valueOf(current - 1));
        });
    }

    private int getInt(EditText et) {
        try { return Integer.parseInt(et.getText().toString()); }
        catch (Exception e) { return 0; }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void showImagePreview() {
        if (selectedImageUri != null) {
            layoutImagePlaceholder.setVisibility(View.GONE);
            imgPreview.setVisibility(View.VISIBLE);
            Glide.with(this).load(selectedImageUri).centerCrop().into(imgPreview);
        }
    }

    private void validateAndPost() {
        String finalTitle = selectedCrop;
        if (selectedCrop.equals("Other")) {
            finalTitle = etOtherTitle.getText().toString().trim();
        }

        if (finalTitle.isEmpty()) {
            Toast.makeText(this, "Please select a crop! 🌾", Toast.LENGTH_SHORT).show();
            return;
        }
        if (etPrice.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter the price per mond", Toast.LENGTH_SHORT).show();
            return;
        }
        if (etCity.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter location 📍", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isEditMode && selectedImageUri == null) {
            Toast.makeText(this, "Please add a photo 📸", Toast.LENGTH_SHORT).show();
            return;
        }

        uploadCropToServer(finalTitle);
    }

    private void uploadCropToServer(String title) {
        loadingOverlay.setVisibility(View.VISIBLE);
        btnPost.setEnabled(false);

        try {
            RequestBody titlePart = createPart(title);
            RequestBody pricePart = createPart(etPrice.getText().toString());
            RequestBody qtyPart = createPart(etQty.getText().toString());
            RequestBody unitPart = createPart("Mond");
            RequestBody descPart = createPart("Fresh Produce");
            RequestBody cityPart = createPart(etCity.getText().toString());

            MultipartBody.Part imagePart = null;
            if (selectedImageUri != null) {
                File file = getFileFromUri(selectedImageUri);
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                imagePart = MultipartBody.Part.createFormData("image", file.getName(), requestFile);
            }

            String token = "Bearer " + sessionManager.getToken();
            ApiService apiService = ApiClient.getClient().create(ApiService.class);

            Call<Listing> call;
            if (isEditMode) {
                RequestBody existingImagesPart = createPart("[]");
                call = apiService.updateCrop(token, existingListing.getId(),
                        titlePart, pricePart, qtyPart, unitPart, descPart, cityPart, existingImagesPart, imagePart);
            } else {
                call = apiService.addCrop(token, titlePart, pricePart, qtyPart, unitPart, descPart, cityPart, imagePart);
            }

            call.enqueue(new Callback<Listing>() {
                @Override
                public void onResponse(Call<Listing> call, Response<Listing> response) {
                    loadingOverlay.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(AddCropActivity.this, "Published Successfully! 🎉", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(AddCropActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                        btnPost.setEnabled(true);
                    }
                }
                @Override
                public void onFailure(Call<Listing> call, Throwable t) {
                    loadingOverlay.setVisibility(View.GONE);
                    btnPost.setEnabled(true);
                    Toast.makeText(AddCropActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            loadingOverlay.setVisibility(View.GONE);
            btnPost.setEnabled(true);
        }
    }

    private RequestBody createPart(String value) { return RequestBody.create(MediaType.parse("text/plain"), value != null ? value : ""); }

    private void preFillData() {
        if(existingListing == null) return;
        etPrice.setText(existingListing.getPrice().replaceAll("[^0-9]", ""));
        etQty.setText("10");
        etCity.setText(existingListing.getLocation());
        if(existingListing.getThumbnailUrl() != null) {
            layoutImagePlaceholder.setVisibility(View.GONE);
            imgPreview.setVisibility(View.VISIBLE);
            Glide.with(this).load(existingListing.getThumbnailUrl()).into(imgPreview);
        }
    }

    private File getFileFromUri(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File tempFile = new File(getCacheDir(), "upload.jpg");
        FileOutputStream outputStream = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) > 0) outputStream.write(buffer, 0, length);
        outputStream.close();
        inputStream.close();
        return tempFile;
    }

    class CropAdapter extends RecyclerView.Adapter<CropAdapter.ViewHolder> {
        List<String> list;
        OnItemClick onItemClick;
        int selectedPos = -1;

        public CropAdapter(List<String> list, OnItemClick onItemClick) {
            this.list = list;
            this.onItemClick = onItemClick;
        }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout layout = new LinearLayout(parent.getContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(16, 16, 16, 16);
            layout.setGravity(android.view.Gravity.CENTER);

            MaterialCardView card = new MaterialCardView(parent.getContext());
            card.setRadius(50);
            card.setCardElevation(4);

            TextView tvIcon = new TextView(parent.getContext());
            tvIcon.setTextSize(32);
            tvIcon.setPadding(25, 25, 25, 25);
            tvIcon.setGravity(android.view.Gravity.CENTER);
            card.addView(tvIcon);

            TextView tvName = new TextView(parent.getContext());
            tvName.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tvName.setTextColor(Color.parseColor("#26352A"));
            tvName.setTextSize(12);

            layout.addView(card);
            layout.addView(tvName);

            return new ViewHolder(layout, tvIcon, tvName, card);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String name = list.get(position);
            holder.tvName.setText(name);

            String icon = "🌱";
            if(name.equals("Wheat")) icon = "🌾";
            else if(name.equals("Rice")) icon = "🍚";
            else if(name.equals("Cotton")) icon = "🌫️";
            else if(name.equals("Sugarcane")) icon = "🎋";
            else if(name.equals("Corn")) icon = "🌽";
            else if(name.equals("Potato")) icon = "🥔";
            else if(name.equals("Tomato")) icon = "🍅";
            else if(name.equals("Onion")) icon = "🧅";
            else if(name.equals("Mango")) icon = "🥭";
            else if(name.equals("Orange")) icon = "🍊";
            else if(name.equals("Apple")) icon = "🍎";
            else if(name.equals("Other")) icon = "➕";

            holder.tvIcon.setText(icon);

            if (selectedPos == position) {
                holder.card.setCardBackgroundColor(Color.parseColor("#E6F0EA"));
                holder.card.setStrokeColor(Color.parseColor("#276749"));
                holder.card.setStrokeWidth(4);
            } else {
                holder.card.setCardBackgroundColor(Color.WHITE);
                holder.card.setStrokeWidth(0);
            }

            holder.itemView.setOnClickListener(v -> {
                int currentPos = holder.getAdapterPosition();
                if (currentPos != RecyclerView.NO_POSITION) {
                    selectedPos = currentPos;
                    notifyDataSetChanged();
                    onItemClick.onClick(name);
                }
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvIcon, tvName;
            MaterialCardView card;
            public ViewHolder(View itemView, TextView icon, TextView name, MaterialCardView card) {
                super(itemView);
                this.tvIcon = icon;
                this.tvName = name;
                this.card = card;
            }
        }
    }

    interface OnItemClick {
        void onClick(String name);
    }
}