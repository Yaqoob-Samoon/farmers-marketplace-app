package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Crop implements Serializable {

    @SerializedName("_id")
    private String id;

    @SerializedName(value = "name", alternate = {"title"})
    private String title;

    @SerializedName(value = "price_per_unit", alternate = {"price", "rate"})
    private String price_per_unit;

    @SerializedName("city")
    private String city;

    @SerializedName("description")
    private String description;

    // --- STARTUP FEATURES (ADDED) ---
    @SerializedName("stock_quantity")
    private String stock; // e.g., "500"

    @SerializedName("unit")
    private String unit; // e.g., "kg", "ton"

    @SerializedName(value = "is_verified", alternate = {"verified"})
    private boolean isVerified;

    @SerializedName(value = "farmer_rating", alternate = {"rating"})
    private float rating;
    // --------------------------------

    @SerializedName(value = "farmer_name", alternate = {"farmerName"})
    private String farmerName;

    @SerializedName(value = "farmer_phone", alternate = {"farmerPhone", "phone"})
    private String farmerPhone;

    @SerializedName("images")
    private List<String> images;

    // --- GETTERS ---
    public String getId() { return id; }
    public String getTitle() { return title; }

    public String getPrice() {
        return price_per_unit != null ? price_per_unit : "0";
    }

    public String getCity() { return city; }
    public String getDescription() { return description; }
    public List<String> getImages() { return images; }

    public String getFarmerName() {
        return farmerName != null ? farmerName : "Unknown Seller";
    }

    public String getFarmerPhone() { return farmerPhone; }

    // New Getters
    public String getStock() { return stock != null ? stock : "0"; }
    public String getUnit() { return unit != null ? unit : "kg"; }
    public boolean isVerified() { return isVerified; }
    public float getRating() { return rating; }
}