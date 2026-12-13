package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    // ✅ MUST MATCH BACKEND: const { phone, password } = req.body;
    @SerializedName("phone")
    private String phone;

    @SerializedName("password")
    private String password;

    public LoginRequest(String phone, String password) {
        this.phone = phone;
        this.password = password;
    }
}