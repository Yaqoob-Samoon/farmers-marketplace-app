package com.example.farmersmarketplaceapp.activities;

import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.fragments.MandiRatesFragment;
import com.example.farmersmarketplaceapp.fragments.MarketplaceFragment;
import com.example.farmersmarketplaceapp.fragments.MyListingsFragment;
import com.example.farmersmarketplaceapp.fragments.NotificationFragment;
import com.example.farmersmarketplaceapp.fragments.OffersFragment;
import com.example.farmersmarketplaceapp.fragments.OrdersFragment;
import com.example.farmersmarketplaceapp.fragments.ProfileFragment;
import com.example.farmersmarketplaceapp.models.Notification;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FarmerDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private ExtendedFloatingActionButton fabAddCrop;
    private SessionManager sessionManager;
    private MaterialToolbar toolbar;

    // Badge Count View
    private TextView tvBadgeCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmer_dashboard);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize Views
        bottomNav = findViewById(R.id.bottomNavFarmer);
        fabAddCrop = findViewById(R.id.fabAddCrop);
        toolbar = findViewById(R.id.toolbar);

        // ✅ 1. SETUP TOOLBAR & BADGE
        toolbar.getMenu().clear();
        toolbar.inflateMenu(R.menu.top_app_bar);

        // Find the "Notifications" item
        MenuItem notifItem = toolbar.getMenu().findItem(R.id.action_notifications);

        if (notifItem != null && notifItem.getActionView() != null) {
            View actionView = notifItem.getActionView();
            tvBadgeCount = actionView.findViewById(R.id.tvBadgeCount);

            actionView.setOnClickListener(v -> {
                loadFragment(new NotificationFragment());
                markNotificationsAsRead();
            });
        }

        // ✅ 2. TOOLBAR CLICK LISTENER
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.action_notifications) {
                loadFragment(new NotificationFragment());
                markNotificationsAsRead();
                return true;
            }
            // ❌ REMOVED: (id == R.id.action_search) cause it was deleted from XML
            else if (id == R.id.action_orders) {
                loadFragment(new OrdersFragment());
                return true;
            }
            return false;
        });

        // Default Load
        if (savedInstanceState == null) {
            loadFragment(new MarketplaceFragment());
        }

        // ✅ 3. BOTTOM NAV LISTENER
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new MarketplaceFragment();
            } else if (id == R.id.nav_rates) {
                selectedFragment = new MandiRatesFragment();
            } else if (id == R.id.nav_dashboard) {
                selectedFragment = new MyListingsFragment();
            } else if (id == R.id.nav_offers) {
                selectedFragment = new OffersFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }

            // "Sell a crop" only on Market and My Farm, so it doesn't cover Log out and other buttons
            if (id == R.id.nav_home || id == R.id.nav_dashboard) {
                fabAddCrop.show();
            } else {
                fabAddCrop.hide();
            }
            return true;
        });

        fabAddCrop.setOnClickListener(v -> {
            Intent intent = new Intent(FarmerDashboardActivity.this, AddCropActivity.class);
            startActivity(intent);
        });

        checkNotifications();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // --- 🔔 NOTIFICATION LOGIC ---

    private void checkNotifications() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();

        api.getNotifications(token).enqueue(new Callback<List<Notification>>() {
            @Override
            public void onResponse(Call<List<Notification>> call, Response<List<Notification>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Notification> list = response.body();

                    int unreadCount = 0;
                    for (Notification n : list) {
                        if (!n.isRead()) {
                            unreadCount++;
                        }
                    }

                    updateBadge(unreadCount);

                    if (unreadCount > 0) {
                        playNotificationSound();
                    }
                }
            }
            @Override
            public void onFailure(Call<List<Notification>> call, Throwable t) {
                // Silent fail
            }
        });
    }

    private void updateBadge(int count) {
        if (tvBadgeCount != null) {
            if (count > 0) {
                tvBadgeCount.setText(String.valueOf(count));
                tvBadgeCount.setVisibility(View.VISIBLE);
            } else {
                tvBadgeCount.setVisibility(View.GONE);
            }
        }
    }

    private void markNotificationsAsRead() {
        if (tvBadgeCount != null) {
            tvBadgeCount.setVisibility(View.GONE);
        }

        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();

        api.markNotificationsRead(token).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                // Success
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                // Failed
            }
        });
    }

    private void playNotificationSound() {
        try {
            Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            Ringtone r = RingtoneManager.getRingtone(getApplicationContext(), notification);
            r.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}