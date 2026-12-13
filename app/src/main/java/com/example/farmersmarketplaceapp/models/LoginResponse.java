package com.example.farmersmarketplaceapp.models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("token")
    private String token;

    @SerializedName("user")
    private UserData user;

    public String getMessage() { return message; }
    public String getToken() { return token; }
    public UserData getUser() { return user; }

    public static class UserData {
        @SerializedName("id")
        private String id;

        @SerializedName("name")
        private String name;

        @SerializedName("role")
        private String role;

        @SerializedName("phone")
        private String phone;

        @SerializedName("profile_image")
        private String profileImage;

        // ✅ ADDED: City Field
        @SerializedName("city")
        private String city;

        public String getId() { return id; }
        public String getName() { return name; }
        public String getRole() { return role; }
        public String getPhone() { return phone; }
        public String getProfileImage() { return profileImage; }

        // ✅ ADDED: Getter
        public String getCity() { return city; }
    }
}