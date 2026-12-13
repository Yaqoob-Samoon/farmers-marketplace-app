package com.example.farmersmarketplaceapp.network;

import com.example.farmersmarketplaceapp.models.Listing;
import com.example.farmersmarketplaceapp.models.LoginRequest;
import com.example.farmersmarketplaceapp.models.LoginResponse;
import com.example.farmersmarketplaceapp.models.MandiRate;
import com.example.farmersmarketplaceapp.models.Offer;
import com.example.farmersmarketplaceapp.models.Transaction;
import com.example.farmersmarketplaceapp.models.Notification;
import com.example.farmersmarketplaceapp.models.User;
import com.example.farmersmarketplaceapp.models.Weather;

import java.util.HashMap;
import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE; // ✅ Added this import
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // --- AUTH ---
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @Multipart
    @POST("auth/register")
    Call<ResponseBody> registerUserMultipart(
            @Part("name") RequestBody name,
            @Part("phone") RequestBody phone,
            @Part("password") RequestBody password,
            @Part("role") RequestBody role,
            @Part("province") RequestBody province,
            @Part("city") RequestBody city,
            @Part MultipartBody.Part profileImage
    );

    // --- CROPS ---
    @GET("crops")
    Call<List<Listing>> getAllCrops();

    @GET("crops/my-crops")
    Call<List<Listing>> getMyCrops(@Header("Authorization") String token);

    @Multipart
    @POST("crops")
    Call<Listing> addCrop(
            @Header("Authorization") String token,
            @Part("title") RequestBody title,
            @Part("price_per_unit") RequestBody price,
            @Part("quantity") RequestBody quantity,
            @Part("unit") RequestBody unit,
            @Part("description") RequestBody description,
            @Part("city") RequestBody city,
            @Part MultipartBody.Part image
    );

    // ✅ FIXED: Cleaned up DELETE method
    @DELETE("crops/{id}")
    Call<ResponseBody> deleteCrop(
            @Header("Authorization") String token,
            @Path("id") String cropId
    );

    @Multipart
    @PUT("crops/{id}")
    Call<Listing> updateCrop(
            @Header("Authorization") String token,
            @Path("id") String cropId,
            @Part("title") RequestBody title,
            @Part("price_per_unit") RequestBody price,
            @Part("quantity") RequestBody quantity,
            @Part("unit") RequestBody unit,
            @Part("description") RequestBody description,
            @Part("city") RequestBody city,
            @Part("existingImages") RequestBody existingImages,
            @Part MultipartBody.Part image
    );

    // --- OFFERS ---
    @POST("offers")
    Call<ResponseBody> sendOffer(@Header("Authorization") String token, @Body Object offerData);

    @GET("offers/received")
    Call<List<Offer>> getReceivedOffers(@Header("Authorization") String token);

    @GET("offers/sent")
    Call<List<Offer>> getSentOffers(@Header("Authorization") String token);

    @PUT("offers/{id}/status")
    Call<ResponseBody> updateOfferStatus(
            @Header("Authorization") String token,
            @Path("id") String offerId,
            @Body HashMap<String, String> statusBody
    );

    @POST("ratings")
    Call<ResponseBody> submitRating(
            @Header("Authorization") String token,
            @Body HashMap<String, Object> ratingData
    );

    // --- TRANSACTIONS ---
    @GET("transactions/my-orders")
    Call<List<Transaction>> getMyOrders(@Header("Authorization") String token);

    @GET("transactions/my-sales")
    Call<List<Transaction>> getMySales(@Header("Authorization") String token);

    @POST("transactions/buy-now")
    Call<ResponseBody> directBuy(
            @Header("Authorization") String token,
            @Body HashMap<String, Object> buyData
    );

    @PUT("transactions/{id}/status")
    Call<ResponseBody> updateTransactionStatus(
            @Header("Authorization") String token,
            @Path("id") String transactionId,
            @Body HashMap<String, String> statusBody
    );

    @GET("notifications")
    Call<List<Notification>> getNotifications(@Header("Authorization") String token);

    @PUT("notifications/mark-read")
    Call<ResponseBody> markNotificationsRead(@Header("Authorization") String token);

    @GET("auth/profile")
    Call<User> getProfile(@Header("Authorization") String token);

    @GET("mandi")
    Call<List<MandiRate>> getMandiRates(
            @Header("Authorization") String token,
            @Query("category") String category
    );

    @GET("weather")
    Call<Weather> getWeather(@Query("city") String city);

    @Multipart
    @PUT("auth/profile")
    Call<User> updateProfile(
            @Header("Authorization") String token,
            @Part("name") RequestBody name,
            @Part("phone") RequestBody phone,
            @Part("city") RequestBody city,
            @Part MultipartBody.Part image
    );
}