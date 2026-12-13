package com.example.farmersmarketplaceapp.activities;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.adapters.OfferAdapter;
import com.example.farmersmarketplaceapp.models.Offer;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OffersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OfferAdapter adapter;
    private TextView tvEmpty;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offers); // Make sure this XML exists

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Received Offers");
        }

        recyclerView = findViewById(R.id.recyclerOffers);
        tvEmpty = findViewById(R.id.tvEmptyOffers);
        session = new SessionManager(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fetchOffers();
    }

    private void fetchOffers() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();

        // ✅ This now works because ApiService returns Call<List<Offer>>
        api.getReceivedOffers(token).enqueue(new Callback<List<Offer>>() {
            @Override
            public void onResponse(Call<List<Offer>> call, Response<List<Offer>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Offer> offers = response.body();

                    if (offers.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        adapter = new OfferAdapter(OffersActivity.this, offers);
                        recyclerView.setAdapter(adapter);
                    }
                } else {
                    Toast.makeText(OffersActivity.this, "Failed to load offers", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Offer>> call, Throwable t) {
                Toast.makeText(OffersActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}