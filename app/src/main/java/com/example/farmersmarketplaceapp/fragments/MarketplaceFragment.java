package com.example.farmersmarketplaceapp.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast; // Import Toast

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.adapters.MarketplaceAdapter;
import com.example.farmersmarketplaceapp.models.Listing;
import com.example.farmersmarketplaceapp.models.Weather;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MarketplaceFragment extends Fragment {

    private RecyclerView recyclerView;
    private MarketplaceAdapter adapter;
    private List<Listing> fullList = new ArrayList<>();
    private ProgressBar progressBar;
    private LinearLayout tvEmptyState;
    private EditText etSearch;
    private ChipGroup chipGroup;
    private SwipeRefreshLayout swipeRefresh;

    private MaterialCardView cardAdvisory;
    private TextView tvAdvisoryTitle, tvAdvisoryBody, tvWeatherTemp;
    private ImageView imgWeatherIcon;

    private SessionManager session;

    private String currentSearchText = "";
    private String currentCategory = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_marketplace, container, false);

        session = new SessionManager(getContext());

        // Initialize Views
        recyclerView = view.findViewById(R.id.recyclerMarketplace);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        etSearch = view.findViewById(R.id.etSearch); // ✅ This is the correct Search Box
        chipGroup = view.findViewById(R.id.chipGroupFilter);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);

        // Weather Views
        cardAdvisory = view.findViewById(R.id.cardAdvisory);
        tvAdvisoryTitle = view.findViewById(R.id.tvAdvisoryTitle);
        tvAdvisoryBody = view.findViewById(R.id.tvAdvisoryBody);
        tvWeatherTemp = view.findViewById(R.id.tvWeatherTemp);
        imgWeatherIcon = view.findViewById(R.id.imgWeatherIcon);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        adapter = new MarketplaceAdapter(getContext(), new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Fetch Data
        fetchCrops();
        fetchSmartAdvisory();

        // 🔍 SEARCH LISTENER (The Magic Part)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchText = s.toString();
                // ✅ Debug Toast: Verify it works! (Remove this line later if annoying)
                // Toast.makeText(getContext(), "Searching: " + currentSearchText, Toast.LENGTH_SHORT).show();
                applyFilters();
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        // 🏷️ CHIP FILTER LISTENER
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = view.findViewById(checkedId);
            if (chip != null) {
                currentCategory = chip.getText().toString();
                Toast.makeText(getContext(), "Filter: " + currentCategory, Toast.LENGTH_SHORT).show();
            } else {
                currentCategory = "All";
            }
            applyFilters();
        });

        // Swipe Refresh
        swipeRefresh.setOnRefreshListener(() -> {
            fetchCrops();
            fetchSmartAdvisory();
        });

        return view;
    }

    // --- 🌤 WEATHER LOGIC ---
    private void fetchSmartAdvisory() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String userCity = session.getCity();
        if (userCity == null || userCity.isEmpty()) userCity = "Lahore";

        api.getWeather(userCity).enqueue(new Callback<Weather>() {
            @Override
            public void onResponse(Call<Weather> call, Response<Weather> response) {
                if (response.isSuccessful() && response.body() != null && getContext() != null) {
                    Weather w = response.body();
                    tvWeatherTemp.setText(w.getCity() + " • " + w.getTemp());
                    tvAdvisoryBody.setText(w.getFarmingAdvice());

                    Glide.with(getContext())
                            .load(w.getIconUrl())
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .into(imgWeatherIcon);

                    String level = w.getAlertLevel();
                    if ("danger".equals(level)) {
                        cardAdvisory.setCardBackgroundColor(Color.parseColor("#D32F2F"));
                        tvAdvisoryTitle.setText("⚠️ CRITICAL ALERT");
                    } else if ("warning".equals(level)) {
                        cardAdvisory.setCardBackgroundColor(Color.parseColor("#F57C00"));
                        tvAdvisoryTitle.setText("⚠️ CAUTION");
                    } else {
                        cardAdvisory.setCardBackgroundColor(Color.parseColor("#43A047"));
                        tvAdvisoryTitle.setText("✅ FARMING UPDATE");
                    }
                }
            }
            @Override
            public void onFailure(Call<Weather> call, Throwable t) {
                if(tvAdvisoryBody != null) tvAdvisoryBody.setText("Weather unavailable.");
            }
        });
    }

    // --- 🚜 CROP LOGIC ---
    private void fetchCrops() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        ApiClient.getClient().create(ApiService.class).getAllCrops().enqueue(new Callback<List<Listing>>() {
            @Override
            public void onResponse(Call<List<Listing>> call, Response<List<Listing>> response) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    fullList.clear();
                    fullList.addAll(response.body());
                    applyFilters(); // Filter immediately after loading
                }
            }

            @Override
            public void onFailure(Call<List<Listing>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
            }
        });
    }

    // --- 🔍 SMART FILTER LOGIC ---
    private void applyFilters() {
        List<Listing> filteredList = new ArrayList<>();

        for (Listing item : fullList) {
            String title = item.getTitle().toLowerCase();
            String city = item.getCity().toLowerCase();
            String search = currentSearchText.toLowerCase();

            // 1. Search Bar Logic (Title OR City)
            boolean matchesSearch = title.contains(search) || city.contains(search);

            // 2. Chip Category Logic
            boolean matchesCategory = false;
            if (currentCategory.equals("All")) {
                matchesCategory = true;
            } else {
                matchesCategory = isCropInCategory(title, currentCategory);
            }

            if (matchesSearch && matchesCategory) {
                filteredList.add(item);
            }
        }

        // Update UI
        if (filteredList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.updateList(filteredList);
        }
    }

    // ✅ HELPER: Maps Titles to Categories
    private boolean isCropInCategory(String title, String category) {
        if (title.contains(category.toLowerCase())) return true;

        if (category.equals("Vegetables")) {
            return title.contains("potato") || title.contains("onion") || title.contains("tomato") ||
                    title.contains("chilli") || title.contains("spinach") || title.contains("carrot") ||
                    title.contains("garlic") || title.contains("pea") || title.contains("okra");
        }
        if (category.equals("Fruits")) {
            return title.contains("apple") || title.contains("mango") || title.contains("banana") ||
                    title.contains("orange") || title.contains("grape") || title.contains("citrus") ||
                    title.contains("guava") || title.contains("peach") || title.contains("melon");
        }
        if (category.equals("Grains")) {
            return title.contains("wheat") || title.contains("rice") || title.contains("maize") ||
                    title.contains("corn") || title.contains("barley") || title.contains("millet");
        }

        return false;
    }
}