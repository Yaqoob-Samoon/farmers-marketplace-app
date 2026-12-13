package com.example.farmersmarketplaceapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.adapters.MandiAdapter;
import com.example.farmersmarketplaceapp.models.MandiRate;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.chip.ChipGroup;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MandiRatesFragment extends Fragment {

    private RecyclerView recyclerView;
    private ChipGroup chipGroup;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mandi_rates, container, false);

        recyclerView = view.findViewById(R.id.recyclerMandi);
        chipGroup = view.findViewById(R.id.chipGroupMandi);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        session = new SessionManager(getContext());

        fetchRates("All");

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String category = "All";
            if (checkedId == R.id.chipVeg) category = "Vegetables";
            else if (checkedId == R.id.chipFruit) category = "Fruits";
            else if (checkedId == R.id.chipGrain) category = "Grains";
            fetchRates(category);
        });

        return view;
    }

    private void fetchRates(String category) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();

        api.getMandiRates(token, category).enqueue(new Callback<List<MandiRate>>() {
            @Override
            public void onResponse(Call<List<MandiRate>> call, Response<List<MandiRate>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recyclerView.setAdapter(new MandiAdapter(response.body()));
                }
            }
            @Override
            public void onFailure(Call<List<MandiRate>> call, Throwable t) {}
        });
    }
}