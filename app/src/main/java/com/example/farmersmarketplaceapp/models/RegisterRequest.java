package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {

    // ✅ FIXED: Changed "full_name" to "name" to match Backend: const { name ... } = req.body;
    @SerializedName("name")
    private String name;

    // ✅ FIXED: Changed "phone_number" to "phone" to match Backend
    @SerializedName("phone")
    private String phone;

    @SerializedName("password")
    private String password;

    @SerializedName("role")
    private String role;

    @SerializedName("province")
    private String province;

    @SerializedName("city")
    private String city;

    public RegisterRequest(String name, String phone, String password, String role, String province, String city) {
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.role = role;
        this.province = province;
        this.city = city;
    }
}