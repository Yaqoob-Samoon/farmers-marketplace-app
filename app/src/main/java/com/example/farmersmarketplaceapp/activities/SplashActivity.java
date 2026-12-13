package com.example.farmersmarketplaceapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {

    // Animation Variables
    Animation topAnim, bottomAnim;
    ImageView logo;
    TextView brandName, brandUrdu, footer;

    // Splash Screen Duration (Increased slightly to 2.5s to let animation finish)
    private static int SPLASH_SCREEN = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Full Screen Mode (Removes Status Bar for Immersive feel)
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_splash);

        // 2. Load Animations
        topAnim = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        bottomAnim = AnimationUtils.loadAnimation(this, R.anim.bottom_animation);

        // 3. Hooks
        logo = findViewById(R.id.logo);
        brandName = findViewById(R.id.tvBrandName);
        brandUrdu = findViewById(R.id.tvBrandUrdu);
        footer = findViewById(R.id.tvFooter);

        // 4. Set Animations
        logo.setAnimation(topAnim);
        brandName.setAnimation(bottomAnim);
        brandUrdu.setAnimation(bottomAnim);
        footer.setAnimation(bottomAnim);

        // 5. Navigation Logic (YOUR ORIGINAL LOGIC PRESERVED)
        new Handler().postDelayed(() -> {
            SessionManager session = new SessionManager(SplashActivity.this);

            if (session.isLoggedIn()) {
                // Get role from session
                String role = session.getRole();
                Log.d("SPLASH_CHECK", "Saved Role: " + role);

                if (role != null && role.equalsIgnoreCase("farmer")) {
                    startActivity(new Intent(SplashActivity.this, FarmerDashboardActivity.class));
                } else {
                    startActivity(new Intent(SplashActivity.this, BuyerDashboardActivity.class));
                }
            } else {
                // Not logged in -> Go to Login
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }

            finish();
        }, SPLASH_SCREEN);
    }
}