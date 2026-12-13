package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Offer implements Serializable {

    @SerializedName("id")
    private String id;

    @SerializedName(value = "offer_amount", alternate = {"price", "amount", "offer_price"})
    private String price;

    @SerializedName("offer_quantity")
    private String quantity;

    @SerializedName(value = "crop_title", alternate = {"cropName", "crop_name"})
    private String cropTitle;

    @SerializedName(value = "buyer_name", alternate = {"buyerName", "buyer"})
    private String buyerName;

    // ✅ NEW: Add this to capture Seller Name for the Buyer Dashboard
    @SerializedName("farmer_name")
    private String farmerName;

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    // --- GETTERS ---
    public String getId() { return id; }
    public String getPrice() { return price != null ? price : "0"; }
    public String getQuantity() { return quantity != null ? quantity : "0"; }
    public String getCropTitle() { return cropTitle != null ? cropTitle : "Unknown Crop"; }

    public String getBuyerName() { return buyerName != null ? buyerName : "Anonymous Buyer"; }

    // ✅ Getter for Farmer Name
    public String getFarmerName() { return farmerName != null ? farmerName : "Unknown Farmer"; }

    public String getStatus() { return status != null ? status : "PENDING"; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
}