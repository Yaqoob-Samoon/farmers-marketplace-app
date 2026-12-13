package com.example.farmersmarketplaceapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    private static final String PREF_NAME = "FarmerAppPrefs";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "name";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_PROFILE_IMAGE = "profile_image";
    private static final String KEY_CITY = "city";

    // ✅ ADDED: Email Key (Required for ProfileFragment)
    private static final String KEY_EMAIL = "email";

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ✅ EXISTING: Kept exactly the same (Login Screen uses this)
    public void saveLoginSession(String token, String userId, String role, String name, String phone, String profileImage, String city) {
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_PROFILE_IMAGE, profileImage);
        editor.putString(KEY_CITY, city);
        editor.apply();
    }

    // ✅ ADDED: saveUser (Required by ProfileFragment to update details)
    public void saveUser(String userId, String name, String email, String role, String token) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_EMAIL, email); // Store the email
        editor.putString(KEY_ROLE, role);
        editor.putString(KEY_TOKEN, token);
        editor.apply();
    }

    public String getName() { return prefs.getString(KEY_NAME, "Valued User"); }
    public String getRole() { return prefs.getString(KEY_ROLE, ""); }
    public String getUserId() { return prefs.getString(KEY_USER_ID, ""); }
    public String getToken() { return prefs.getString(KEY_TOKEN, null); }
    public String getPhone() { return prefs.getString(KEY_PHONE, "N/A"); }
    public String getProfileImage() { return prefs.getString(KEY_PROFILE_IMAGE, null); }

    // ✅ ADDED: getCity
    public String getCity() {
        return prefs.getString(KEY_CITY, "Lahore");
    }

    // ✅ ADDED: getEmail (Fixes the error in ProfileFragment)
    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.contains(KEY_TOKEN);
    }
}