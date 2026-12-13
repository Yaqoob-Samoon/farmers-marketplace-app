package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;

public class Weather {
    @SerializedName("city")
    private String city;

    @SerializedName("temp")
    private double temp;

    @SerializedName("description")
    private String description;

    @SerializedName("humidity")
    private int humidity;

    @SerializedName("wind")
    private double wind;

    @SerializedName("icon")
    private String iconUrl;

    // ✅ NEW: Smart Farming Fields
    @SerializedName("farming_advice")
    private String farmingAdvice;

    @SerializedName("alert_level")
    private String alertLevel; // "danger", "warning", "safe"

    // Getters
    public String getCity() { return city; }

    public String getTemp() { return String.format("%.1f°C", temp); }

    public String getDescription() {
        if (description != null && !description.isEmpty()) {
            return description.substring(0, 1).toUpperCase() + description.substring(1);
        }
        return "Unknown";
    }

    public String getIconUrl() { return iconUrl; }

    // ✅ New Getters
    public String getFarmingAdvice() {
        return (farmingAdvice != null) ? farmingAdvice : "No advisory available.";
    }

    public String getAlertLevel() { return alertLevel; }
}