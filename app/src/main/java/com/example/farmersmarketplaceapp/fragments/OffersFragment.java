package com.example.farmersmarketplaceapp.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmersmarketplaceapp.R;
// If you created BuyerOfferAdapter in previous steps, import it here.
// Otherwise, we use OfferAdapter (but note: it shows buttons).
import com.example.farmersmarketplaceapp.adapters.OfferAdapter;
import com.example.farmersmarketplaceapp.models.Offer;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OffersFragment extends Fragment {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private OfferAdapter adapter;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_offers, container, false);

        sessionManager = new SessionManager(getContext());

        recyclerView = view.findViewById(R.id.recyclerMarket); // XML ID: recyclerMarket
        layoutEmpty = view.findViewById(R.id.layoutEmptyOffers); // XML ID: layoutEmptyOffers

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        fetchOffers();

        return view;
    }

    private void fetchOffers() {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();
        String role = sessionManager.getRole();

        Call<List<Offer>> call;

        // ✅ LOGIC UPDATE: Switch API based on User Role
        if ("farmer".equalsIgnoreCase(role)) {
            // Farmers see offers they RECEIVED
            call = apiService.getReceivedOffers(token);
        } else {
            // Buyers see offers they SENT (This was the missing part)
            call = apiService.getSentOffers(token);
        }

        call.enqueue(new Callback<List<Offer>>() {
            @Override
            public void onResponse(Call<List<Offer>> call, Response<List<Offer>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Offer> offers = response.body();

                    if (offers.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);

                        // Note: If you have BuyerOfferAdapter, use it here for buyers
                        adapter = new OfferAdapter(getContext(), offers);
                        recyclerView.setAdapter(adapter);
                    }
                } else {
                    showError("Failed to load offers: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Offer>> call, Throwable t) {
                showError("Network Error: " + t.getMessage());
                Log.e("OffersFragment", "Error: " + t.getMessage());
            }
        });
    }

    private void showError(String msg) {
        if (getContext() != null) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }
}