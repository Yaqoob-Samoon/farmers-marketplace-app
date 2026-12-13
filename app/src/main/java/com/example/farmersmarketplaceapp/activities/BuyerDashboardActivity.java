package com.example.farmersmarketplaceapp.activities;

import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.fragments.MandiRatesFragment;
import com.example.farmersmarketplaceapp.fragments.MarketplaceFragment;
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

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BuyerDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private SessionManager sessionManager;
    private MaterialToolbar toolbar;

    // Badge Count View for the Bell Icon
    private TextView tvBadgeCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buyer_dashboard);

        sessionManager = new SessionManager(this);

        // Check Login Status
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize Views
        bottomNav = findViewById(R.id.bottomNavBuyer);
        toolbar = findViewById(R.id.toolbar);

        // =================================================================
        // 🔔 1. SETUP TOOLBAR & NOTIFICATIONS (Added this logic)
        // =================================================================
        toolbar.getMenu().clear();
        toolbar.inflateMenu(R.menu.top_app_bar); // Use the shared top menu

        // Find the "Notifications" bell item
        MenuItem notifItem = toolbar.getMenu().findItem(R.id.action_notifications);

        if (notifItem != null && notifItem.getActionView() != null) {
            View actionView = notifItem.getActionView();
            tvBadgeCount = actionView.findViewById(R.id.tvBadgeCount); // Find the red circle

            // Make the bell icon clickable
            actionView.setOnClickListener(v -> {
                loadFragment(new NotificationFragment());
                markNotificationsAsRead();
            });
        }

        // Handle Toolbar Clicks (for fallback or other icons)
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_notifications) {
                loadFragment(new NotificationFragment());
                markNotificationsAsRead();
                return true;
            } else if (id == R.id.action_orders) {
                loadFragment(new OrdersFragment());
                return true;
            }
            return false;
        });

        // =================================================================
        // 🏠 2. BOTTOM NAVIGATION (Kept your existing logic)
        // =================================================================

        // Default Load
        if (savedInstanceState == null) {
            loadFragment(new MarketplaceFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                selectedFragment = new MarketplaceFragment();
            } else if (id == R.id.nav_rates) {
                selectedFragment = new MandiRatesFragment();
            } else if (id == R.id.nav_offers) {
                selectedFragment = new OffersFragment();
            } else if (id == R.id.nav_orders) {
                selectedFragment = new OrdersFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            return true;
        });

        // Start checking for notifications
        checkNotifications();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // =================================================================
    // 🔔 3. NOTIFICATION HELPER METHODS
    // =================================================================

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
                // Silent failure (don't disturb user)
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
                // Server updated
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                // Network error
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