package com.example.farmersmarketplaceapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.models.Listing;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.HashMap;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CropDetailActivity extends AppCompatActivity {

    private Listing listing;
    private SessionManager sessionManager;
    private Button btnOffer;
    private Button btnBuyNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Transparent Status Bar
        Window window = getWindow();
        window.setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        setContentView(R.layout.activity_crop_detail);

        sessionManager = new SessionManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        if (getIntent().getExtras() != null) {
            listing = (Listing) getIntent().getSerializableExtra("listing_data");
        }

        if (listing == null) {
            Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupViews();
    }

    private void setupViews() {
        ImageView imgCrop = findViewById(R.id.imgCropDetail);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvUnit = findViewById(R.id.tvDetailUnit);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvFarmer = findViewById(R.id.tvDetailFarmer);
        TextView tvDesc = findViewById(R.id.tvDetailDesc);
        TextView tvQty = findViewById(R.id.tvDetailQty);
        ImageView imgVerified = findViewById(R.id.imgVerified);
        Chip chipRating = findViewById(R.id.chipRating);

        btnOffer = findViewById(R.id.btnMakeOffer);
        btnBuyNow = findViewById(R.id.btnBuyNow);

        tvTitle.setText(listing.getTitle());
        tvPrice.setText(listing.getPriceDisplay());
        tvUnit.setText(listing.getUnit());
        tvLocation.setText(listing.getLocation());
        tvFarmer.setText(listing.getFarmerName());
        // "100.00" -> "100", "12.50" -> "12.5"
        String qty = listing.getQuantity() != null ? listing.getQuantity() : "0";
        try {
            qty = new java.math.BigDecimal(qty).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException ignored) { }
        tvQty.setText(qty + " " + (listing.getUnit() != null ? listing.getUnit().replace("/", "").trim() : ""));

        tvDesc.setText(TextUtils.isEmpty(listing.getDescription()) ? "No description provided." : listing.getDescription());
        chipRating.setText(listing.getRatingText());
        imgVerified.setVisibility(listing.isVerified() ? View.VISIBLE : View.GONE);

        Glide.with(this).load(listing.getThumbnailUrl()).placeholder(R.color.primary_light).centerCrop().into(imgCrop);

        String myId = sessionManager.getUserId();

        // ✅ CHECK QUANTITY (Fix for Sold Out items)
        double quantity = 0;
        try {
            if (listing.getQuantity() != null) {
                quantity = Double.parseDouble(listing.getQuantity());
            }
        } catch (Exception e) {
            quantity = 0;
        }

        if (myId != null && myId.equals(listing.getFarmerId())) {
            // Farmer viewing their own listing
            btnOffer.setVisibility(View.GONE);
            btnBuyNow.setVisibility(View.GONE);
        }
        else if (quantity <= 0) {
            // ✅ SOLD OUT: Hide buttons and show red status
            btnOffer.setVisibility(View.GONE);
            btnBuyNow.setVisibility(View.GONE);

            tvTitle.setText(listing.getTitle() + " · Sold out");
            tvTitle.setTextColor(android.graphics.Color.parseColor("#B3261E"));
        }
        else {
            // Available for Buyer
            btnOffer.setVisibility(View.VISIBLE);
            btnBuyNow.setVisibility(View.VISIBLE);

            btnOffer.setOnClickListener(v -> showMakeOfferDialog());
            btnBuyNow.setOnClickListener(v -> showBuyNowDialog());
        }
    }

    // --- DIALOG: BUY NOW (With Payment Selection) ---
    private void showBuyNowDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_buy_now, null);
        builder.setView(view);

        TextView tvSummary = view.findViewById(R.id.tvBuySummary);
        RadioGroup rgPayment = view.findViewById(R.id.rgPayment);
        Button btnConfirm = view.findViewById(R.id.btnConfirmOrder);

        tvSummary.setText("Buying " + listing.getQuantity() + " " + listing.getUnit() +
                "\nTotal: " + listing.getPriceDisplay());

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnConfirm.setOnClickListener(v -> {
            int selectedId = rgPayment.getCheckedRadioButtonId();
            String paymentMode = "Cash on Pickup"; // Default
            if (selectedId == R.id.rbBank) paymentMode = "Bank Transfer";

            dialog.dismiss();
            submitDirectBuy(paymentMode);
        });

        dialog.show();
    }

    // --- API CALL: SUBMIT BUY ---
    private void submitDirectBuy(String paymentMode) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();

        HashMap<String, Object> data = new HashMap<>();
        data.put("listing_id", listing.getId());
        data.put("price", Double.parseDouble(listing.getPrice()));
        try {
            data.put("quantity", Double.parseDouble(listing.getQuantity()));
        } catch (Exception e) {
            data.put("quantity", 0);
        }
        data.put("payment_mode", paymentMode);

        api.directBuy(token, data).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    try {
                        String jsonString = response.body().string();
                        JSONObject jsonObject = new JSONObject(jsonString);

                        if (jsonObject.has("farmer")) {
                            JSONObject farmerObj = jsonObject.getJSONObject("farmer");
                            String farmerName = farmerObj.getString("name");
                            String farmerPhone = farmerObj.getString("phone");

                            showSuccessInteractionDialog(farmerName, farmerPhone);
                        } else {
                            Toast.makeText(CropDetailActivity.this, "Order Placed!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        finish();
                    }
                } else {
                    Toast.makeText(CropDetailActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(CropDetailActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- DIALOG: REAL INTERACTION (CALL FARMER) ---
    private void showSuccessInteractionDialog(String name, String phone) {
        new AlertDialog.Builder(this)
                .setTitle("🎉 Order Placed!")
                .setMessage("Your deal is locked with " + name + ".\n\nPlease call them now to arrange the pickup truck and payment.")
                .setPositiveButton("📞 Call Farmer Now", (dialog, which) -> {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + phone));
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Later", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    // --- DIALOG: MAKE OFFER (Existing) ---
    private void showMakeOfferDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_make_offer, null);
        builder.setView(dialogView);

        TextInputEditText etAmount = dialogView.findViewById(R.id.etOfferAmount);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.etOfferQuantity);
        TextInputEditText etMessage = dialogView.findViewById(R.id.etOfferMessage);
        TextView tvAvailable = dialogView.findViewById(R.id.tvAvailableQty);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmitOffer);

        if (listing.getQuantity() != null) {
            etQuantity.setText(listing.getQuantity());
            tvAvailable.setText("Available: " + listing.getQuantity() + " " + listing.getRawUnit());
        }

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnSubmit.setOnClickListener(v -> {
            String amount = etAmount.getText().toString().trim();
            String quantity = etQuantity.getText().toString().trim();
            String message = etMessage.getText().toString().trim();

            if (amount.isEmpty()) { etAmount.setError("Price is required"); return; }
            if (quantity.isEmpty()) { etQuantity.setError("Quantity is required"); return; }

            submitOfferToBackend(amount, quantity, message, dialog);
        });

        dialog.show();
    }

    private void submitOfferToBackend(String amount, String quantity, String message, AlertDialog dialog) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();

        HashMap<String, Object> offerData = new HashMap<>();
        offerData.put("listing_id", listing.getId());
        offerData.put("offer_amount", Double.parseDouble(amount));
        offerData.put("offer_quantity", Double.parseDouble(quantity));
        offerData.put("message", message);

        Call<ResponseBody> call = apiService.sendOffer(token, offerData);
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(CropDetailActivity.this, "Offer Sent!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(CropDetailActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(CropDetailActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}