package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class MarketCrop implements Serializable {

    // 1. MAPPING: Change the text inside ("...") to match your Node.js JSON response exactly!

    @SerializedName("_id")  // MongoDB usually sends "_id"
    private String id;

    @SerializedName("crop_name") // Backend likely calls it 'crop_name', not 'title'
    private String title;

    @SerializedName("price")
    private String price;

    @SerializedName("unit_type") // e.g., 'unit_type' vs 'unit'
    private String unit;

    @SerializedName("location")
    private String location;

    @SerializedName("farmer_name") // Backend likely uses snake_case
    private String farmerName;

    @SerializedName("rating")
    private float rating;

    @SerializedName("image_url") // Backend likely uses 'image_url' or 'photo'
    private String imageUrl;

    @SerializedName("is_verified")
    private boolean isVerified;

    // 2. Empty Constructor (Required by Gson/Retrofit)
    public MarketCrop() {
    }

    // 3. Full Constructor
    public MarketCrop(String id, String title, String price, String unit, String location, String farmerName, float rating, String imageUrl, boolean isVerified) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.unit = unit;
        this.location = location;
        this.farmerName = farmerName;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.isVerified = isVerified;
    }

    // 4. Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getPrice() { return price; }
    public String getUnit() { return unit; }
    public String getLocation() { return location; }
    public String getFarmerName() { return farmerName; }
    public float getRating() { return rating; }
    public String getImageUrl() { return imageUrl; }
    public boolean isVerified() { return isVerified; }
}