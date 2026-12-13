package com.example.farmersmarketplaceapp.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.activities.AddCropActivity;
import com.example.farmersmarketplaceapp.activities.CropDetailActivity;
import com.example.farmersmarketplaceapp.models.Listing;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MarketplaceAdapter extends RecyclerView.Adapter<MarketplaceAdapter.ViewHolder> {

    private Context context;
    private List<Listing> listingList;
    private SessionManager sessionManager;
    private String currentUserId;
    private TextToSpeech tts;

    public MarketplaceAdapter(Context context, List<Listing> listingList) {
        this.context = context;
        this.listingList = listingList;
        this.sessionManager = new SessionManager(context);
        this.currentUserId = sessionManager.getUserId();

        // 🔊 Initialize Voice Engine
        tts = new TextToSpeech(context, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.US);
            }
        });
    }

    public void updateList(List<Listing> newList) {
        this.listingList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_crop, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Listing listing = listingList.get(position);

        // ✅ NORMAL: Just show the real title
        holder.tvTitle.setText(listing.getTitle());

        // Price
        holder.tvPrice.setText(listing.getPriceDisplay() + " " + listing.getUnit());

        // Location
        holder.tvLocation.setText(listing.getCity());

        // Farmer Name
        String seller = listing.getFarmerName() != null ? listing.getFarmerName() : "Unknown";
        holder.tvFarmer.setText(seller);

        holder.tvRating.setText(listing.getRatingShort()); // real average rating from the API

        // 🔊 AUDIO FEATURE
        holder.tvTitle.setOnClickListener(v -> {
            String textToSay = listing.getTitle() + ". Price " + listing.getPrice() + " Rupees.";
            Toast.makeText(context, "🔊 Playing Audio...", Toast.LENGTH_SHORT).show();
            tts.speak(textToSay, TextToSpeech.QUEUE_FLUSH, null, null);
        });

        // ✅ NORMAL: Load Images Standard Way (No Hidden Logic)
        holder.imgCrop.setVisibility(View.VISIBLE); // Ensure image is visible
        if (listing.getImages() != null && !listing.getImages().isEmpty()) {
            Glide.with(context)
                    .load(listing.getImages().get(0))
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.imgCrop);
        } else {
            holder.imgCrop.setImageResource(R.drawable.ic_launcher_background);
        }

        // Load Farmer Avatar
        if (listing.getFarmerImage() != null && !listing.getFarmerImage().isEmpty()) {
            Glide.with(context)
                    .load(listing.getFarmerImage())
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .circleCrop()
                    .into(holder.imgFarmerAvatar);
        } else {
            holder.imgFarmerAvatar.setImageResource(R.drawable.ic_person);
        }

        // Security Logic (Show Menu if Owner)
        boolean isOwner = currentUserId != null && currentUserId.equals(listing.getFarmerId());

        if (isOwner) {
            holder.btnMenu.setVisibility(View.VISIBLE);
            holder.btnContact.setVisibility(View.GONE);
        } else {
            holder.btnMenu.setVisibility(View.GONE);
            holder.btnContact.setVisibility(View.VISIBLE);
        }

        // 🛑 STATUS LOGIC (Sold vs Available)
        if (!isOwner) {
            if (listing.getStatus() != null && listing.getStatus().equalsIgnoreCase("SOLD")) {
                holder.btnContact.setText("Sold out");
                holder.btnContact.setIcon(null);
                holder.btnContact.setEnabled(false);
                holder.btnContact.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#B9C5BC")));
            } else {
                holder.btnContact.setText("View crop"); // opens the detail page
                holder.btnContact.setIcon(null);
                holder.btnContact.setEnabled(true);
                holder.btnContact.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#276749")));
            }
        }

        // Handle Menu (Edit/Delete)
        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.btnMenu);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");

            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Delete")) {
                    showDeleteDialog(listing.getId(), position);
                } else if (item.getTitle().equals("Edit")) {
                    Intent intent = new Intent(context, AddCropActivity.class);
                    intent.putExtra("isEditMode", true);
                    intent.putExtra("listing_data", listing);
                    context.startActivity(intent);
                }
                return true;
            });
            popup.show();
        });

        // Click Listeners
        holder.itemView.setOnClickListener(v -> openDetail(listing));

        holder.btnContact.setOnClickListener(v -> {
            if (listing.getStatus() == null || !listing.getStatus().equalsIgnoreCase("SOLD")) {
                openDetail(listing);
            }
        });
    }

    private void openDetail(Listing listing) {
        Intent intent = new Intent(context, CropDetailActivity.class);
        intent.putExtra("listing_data", listing);
        context.startActivity(intent);
    }

    private void showDeleteDialog(String id, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Listing")
                .setMessage("Are you sure? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteListingAPI(id, position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteListingAPI(String id, int position) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + sessionManager.getToken();

        api.deleteCrop(token, id).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    listingList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, listingList.size());
                    Toast.makeText(context, "Listing Deleted Successfully", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        String errorMsg = response.errorBody().string();
                        Toast.makeText(context, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(context, "Delete Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(context, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() { return listingList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPrice, tvLocation, tvFarmer, tvRating;
        ImageView imgCrop, imgFarmerAvatar;
        ImageButton btnMenu;
        MaterialButton btnContact;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvCropTitle);
            tvPrice = itemView.findViewById(R.id.tvPriceBadge);
            tvLocation = itemView.findViewById(R.id.tvCropCity);
            tvFarmer = itemView.findViewById(R.id.tvFarmerName);
            tvRating = itemView.findViewById(R.id.tvRating);
            imgCrop = itemView.findViewById(R.id.imgCrop);
            imgFarmerAvatar = itemView.findViewById(R.id.imgFarmerAvatar);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            btnContact = itemView.findViewById(R.id.btnContactBuy);

            // ✅ REMOVED the viva TextView
        }
    }
}