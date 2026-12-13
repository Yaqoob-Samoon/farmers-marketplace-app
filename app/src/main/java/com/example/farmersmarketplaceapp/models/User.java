package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("phone")
    private String phone;

    @SerializedName("role")
    private String role;

    @SerializedName("profile_image")
    private String profileImage;

    @SerializedName("rating")
    private String rating;

    @SerializedName("rating_count")
    private int ratingCount;

    // ✅ ADD THESE FIELDS (This fixes the error)
    @SerializedName("city")
    private String city;

    @SerializedName("province")
    private String province;

    // --- GETTERS ---
    public String getId() { return id; }

    public String getName() { return name != null ? name : "User"; }

    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getProfileImage() { return profileImage; }

    public String getRating() {
        return (rating != null && !rating.isEmpty()) ? rating : "0.0";
    }

    public int getRatingCount() { return ratingCount; }

    // ✅ ADD THESE METHODS (This fixes the error)
    public String getCity() {
        return (city != null && !city.isEmpty()) ? city : "Unknown City";
    }

    public String getProvince() {
        return (province != null && !province.isEmpty()) ? province : "";
    }
}