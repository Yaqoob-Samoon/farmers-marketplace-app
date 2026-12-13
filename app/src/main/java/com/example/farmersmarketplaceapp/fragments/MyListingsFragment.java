package com.example.farmersmarketplaceapp.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.adapters.MarketplaceAdapter;
import com.example.farmersmarketplaceapp.models.Listing;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyListingsFragment extends Fragment {

    private RecyclerView recyclerView;
    private LinearLayout emptyLayout;
    private EditText etSearch;
    private List<Listing> fullList = new ArrayList<>();
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_listings, container, false);

        // Initialize Views
        recyclerView = view.findViewById(R.id.recyclerMyCrops);
        emptyLayout = view.findViewById(R.id.layoutEmptyMyCrops);
        etSearch = view.findViewById(R.id.etSearchCrops);
        sessionManager = new SessionManager(requireContext());

        // Setup 2-column Grid
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // Setup Search Listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fetchMyCrops();
        return view;
    }

    private void fetchMyCrops() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();

        api.getMyCrops(token).enqueue(new Callback<List<Listing>>() {
            @Override
            public void onResponse(Call<List<Listing>> call, Response<List<Listing>> response) {
                if (isAdded() && response.isSuccessful() && response.body() != null) {
                    fullList = response.body();
                    updateListUI(fullList); // Refresh the list
                }
            }

            @Override
            public void onFailure(Call<List<Listing>> call, Throwable t) {
                if (isAdded()) Toast.makeText(getContext(), "Sync Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filter(String query) {
        List<Listing> filteredList = new ArrayList<>();
        for (Listing item : fullList) {
            if (item.getTitle().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(item);
            }
        }
        updateListUI(filteredList); // Update UI with filtered data
    }

    private void updateListUI(List<Listing> list) {
        if (list.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyLayout.setVisibility(View.GONE);

            // ✅ IMPORTANT: The 'true' flag ensures the MarketplaceAdapter shows
            // the management menu (btnMenu) instead of the contact button.
            MarketplaceAdapter adapter = new MarketplaceAdapter(getContext(), list);
            recyclerView.setAdapter(adapter);
        }
    }
}