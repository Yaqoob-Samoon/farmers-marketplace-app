package com.example.farmersmarketplaceapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import java.util.HashMap;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RatingActivity extends AppCompatActivity {
    EditText etComment;
    RatingBar ratingBar;
    Button btnSubmit;
    String offerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        // 1. Initialize Views
        ratingBar = findViewById(R.id.ratingBar);
        etComment = findViewById(R.id.etComment);
        btnSubmit = findViewById(R.id.btnSubmitRating);

        offerId = getIntent().getStringExtra("offer_id");

        btnSubmit.setOnClickListener(v -> {
            // 2. GET RATING VALUE
            float ratingFloat = ratingBar.getRating();
            int finalRating = Math.round(ratingFloat);

            if (finalRating == 0) {
                Toast.makeText(this, "Please select a star rating", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiService api = ApiClient.getClient().create(ApiService.class);
            SessionManager session = new SessionManager(this);

            // ✅ FIX 1: Add "Bearer " prefix, otherwise Server will reject it
            String token = "Bearer " + session.getToken();

            // ✅ FIX 2: Use HashMap explicitly to match ApiService
            HashMap<String, Object> ratingData = new HashMap<>();
            ratingData.put("offer_id", offerId);
            ratingData.put("rating_value", finalRating);
            ratingData.put("comment", etComment.getText().toString());

            api.submitRating(token, ratingData).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(RatingActivity.this, "Rated Successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(RatingActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(RatingActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}