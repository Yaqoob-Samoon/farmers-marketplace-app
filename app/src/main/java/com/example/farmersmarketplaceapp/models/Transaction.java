package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Transaction implements Serializable {

    @SerializedName("id")
    private String id;

    // ✅ ADDED: Capture the seller_id from backend
    @SerializedName("seller_id")
    private String sellerId;

    @SerializedName("final_amount")
    private String amount;

    @SerializedName("status")
    private String status;

    @SerializedName("crop_title")
    private String title;

    @SerializedName("images")
    private List<String> images;

    @SerializedName("other_party_name")
    private String partyName;

    @SerializedName("other_party_phone")
    private String phone;

    @SerializedName("created_at")
    private String createdAt;

    // --- GETTERS ---
    public String getId() { return id; }

    // ✅ GETTER for Seller ID
    public String getSellerId() { return sellerId; }

    public String getAmount() { return amount != null ? amount : "0"; }
    public String getStatus() { return status != null ? status : "PENDING"; }
    public String getTitle() { return title != null ? title : "Unknown Crop"; }
    public List<String> getImages() { return images; }
    public String getPartyName() { return partyName != null ? partyName : "Unknown User"; }
    public String getPhone() { return phone; }
    public String getCreatedAt() { return createdAt; }

    public String getImageUrl() {
        if (images != null && !images.isEmpty()) {
            String img = images.get(0);
            if (!img.startsWith("http")) {
                return "https://farmers-marketplace-api.onrender.com/uploads/" + img;
            }
            return img;
        }
        return null;
    }
}