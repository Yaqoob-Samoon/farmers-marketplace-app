package com.example.farmersmarketplaceapp.models;
import com.google.gson.annotations.SerializedName;

public class MandiRate {
    @SerializedName("crop_name") private String cropName;
    @SerializedName("city") private String city;
    @SerializedName("min_price") private String minPrice;
    @SerializedName("max_price") private String maxPrice;
    @SerializedName("trend") private String trend;

    // ✅ NEW FIELD
    @SerializedName("image_url") private String imageUrl;

    public String getCropName() { return cropName; }
    public String getCity() { return city; }
    public String getPriceRange() { return minPrice + " - " + maxPrice; }
    public String getTrend() { return trend; }

    // ✅ NEW GETTER
    public String getImageUrl() { return imageUrl; }
}