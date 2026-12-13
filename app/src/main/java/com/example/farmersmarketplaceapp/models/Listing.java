package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Listing implements Serializable {

    // --- IDS ---
    @SerializedName(value = "_id", alternate = {"id"})
    private String id;

    @SerializedName(value = "farmer_id", alternate = {"farmerId"})
    private String farmerId;

    // --- FARMER DETAILS ---
    @SerializedName("farmer_name")
    private String farmerName;

    // ✅ NEW: Farmer Profile Image (from Backend JOIN)
    @SerializedName("farmer_image")
    private String farmerImage;

    // --- CROP DETAILS ---
    @SerializedName("title")
    private String title;

    // We use String to be safe (backend might send 500 or "500")
    @SerializedName(value = "price_per_unit", alternate = {"price"})
    private String price;

    @SerializedName("quantity")
    private String quantity;

    @SerializedName("unit")
    private String unit;

    @SerializedName("city")
    private String city;

    @SerializedName("description")
    private String description;

    @SerializedName("avg_rating")
    private double avgRating;

    @SerializedName("images")
    private List<String> images;

    @SerializedName("is_verified")
    private boolean isVerified;

    // ✅ ADDED: Status Field (SOLVES THE ERROR)
    @SerializedName("status")
    private String status;

    // ==========================================
    // ✅ 1. STANDARD GETTERS
    // ==========================================

    public String getId() {
        return id;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public String getFarmerImage() {
        return farmerImage;
    }

    public String getTitle() {
        return title;
    }

    public String getCity() {
        return city;
    }

    public String getDescription() {
        return description;
    }

    public String getQuantity() {
        return quantity;
    }

    public List<String> getImages() {
        return images;
    }

    public boolean isVerified() {
        return isVerified;
    }

    // ✅ ADDED: Getter for Status
    public String getStatus() {
        return status;
    }

    // ✅ ADDED: Setter for Status
    public void setStatus(String status) {
        this.status = status;
    }

    // ==========================================
    // ✅ 2. HELPER METHODS (Restored Your Logic)
    // ==========================================

    // Safe way to get farmer name
    public String getFarmerName() {
        return farmerName != null ? farmerName : "Unknown Farmer";
    }

    // Returns "Lahore" or "Unknown Location"
    public String getLocation() {
        return city != null ? city : "Unknown Location";
    }

    // ✅ Restored: Automatically adds "/ " prefix (e.g., "/ kg")
    public String getUnit() {
        return unit != null ? "/ " + unit : "";
    }

    // Returns raw unit if needed (e.g. "kg")
    public String getRawUnit() {
        return unit;
    }

    // ✅ Restored: Returns formatted price (e.g., "PKR 500")
    public String getPrice() {
        return price;
    }

    public String getPriceDisplay() {
        if (price == null || price.isEmpty()) return "PKR 0";
        // Simple formatting to remove decimals if .00
        try {
            double p = Double.parseDouble(price);
            if (p == (long) p) {
                return "PKR " + (long) p;
            }
        } catch (Exception e) {
            // ignore
        }
        return "PKR " + price;
    }

    // Returns rating: "4.5 ★" or "New"
    public String getRatingText() {
        return avgRating > 0 ? avgRating + " ★" : "New";
    }

    // Returns the first image URL or null (for Glide)
    public String getThumbnailUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0);
        }
        return null;
    }
}