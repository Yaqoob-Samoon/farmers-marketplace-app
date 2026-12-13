package com.example.farmersmarketplaceapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.farmersmarketplaceapp.R;
// ✅ Check this import! If your file is in 'activities', delete this line and press Alt+Enter
import com.example.farmersmarketplaceapp.fragments.MarketplaceFragment;
import com.example.farmersmarketplaceapp.fragments.OffersFragment;
import com.example.farmersmarketplaceapp.fragments.ProfileFragment;
import com.example.farmersmarketplaceapp.network.SocketHandler;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import io.socket.client.Socket;

public class MainActivity extends AppCompatActivity {

    private Socket mSocket;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        // --- 1. REAL-TIME CONNECTION (Startup Feature) ---
        // This ensures Buyers get live updates too
        SocketHandler.establishConnection();
        mSocket = SocketHandler.getSocket();

        String userId = sessionManager.getUserId();
        if (userId != null) {
            // Join private room to receive personal notifications
            mSocket.emit("join_room", userId);
        }

        // Listen for Notifications (e.g., Farmer accepted your offer)
        mSocket.on("notification", args -> {
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "🔔 New Notification Received!", Toast.LENGTH_SHORT).show();
            });
        });
        // --------------------------------------------------

        // 2. Load Default Fragment (Marketplace)
        if (savedInstanceState == null) {
            loadFragment(new MarketplaceFragment());
        }

        // 3. Navigation Logic
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new MarketplaceFragment();
            } else if (id == R.id.nav_offers) {
                fragment = new OffersFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close socket when app is killed to save resources
        SocketHandler.closeConnection();
    }
}