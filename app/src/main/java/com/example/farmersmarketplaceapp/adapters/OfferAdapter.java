package com.example.farmersmarketplaceapp.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.models.Offer;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;

import java.util.HashMap;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OfferAdapter extends RecyclerView.Adapter<OfferAdapter.ViewHolder> {
    private Context context;
    private List<Offer> offerList;
    private SessionManager session;
    private String userRole; // To check if user is Buyer or Farmer

    public OfferAdapter(Context context, List<Offer> offerList) {
        this.context = context;
        this.offerList = offerList;
        this.session = new SessionManager(context);
        this.userRole = session.getRole().toLowerCase(); // "farmer" or "buyer"
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_offer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Offer offer = offerList.get(position);

        // 1. Set Basic Data
        holder.tvCrop.setText(offer.getCropTitle());
        holder.tvAmount.setText("PKR " + offer.getPrice());

        String currentStatus = offer.getStatus().toUpperCase();
        holder.tvStatus.setText(currentStatus);

        // 2. ✅ SMART LOGIC: Show correct name based on who is logged in
        if (userRole.equals("buyer")) {
            // Buyer wants to know who the Seller is
            holder.tvBuyer.setText("Seller: " + offer.getFarmerName());

            // Buyer CANNOT Accept/Reject -> Hide Buttons
            holder.layoutButtons.setVisibility(View.GONE);

        } else {
            // Farmer wants to know who the Buyer is
            holder.tvBuyer.setText("Buyer: " + offer.getBuyerName());

            // 3. Button Visibility (Only for Farmer & Pending)
            if ("PENDING".equals(currentStatus)) {
                holder.layoutButtons.setVisibility(View.VISIBLE);
            } else {
                holder.layoutButtons.setVisibility(View.GONE);
            }
        }

        // 4. Status Colors
        if ("ACCEPTED".equals(currentStatus)) {
            holder.tvStatus.setTextColor(Color.parseColor("#276749")); // Green
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6F0EA")));
        } else if ("REJECTED".equals(currentStatus)) {
            holder.tvStatus.setTextColor(Color.parseColor("#B3261E")); // Red
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F9E5E3")));
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#8A6116")); // Orange
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FBF1DC")));
        }

        // 5. Button Click Listeners (Only works if buttons are visible)
        holder.btnAccept.setOnClickListener(v -> updateOfferStatus(offer, "ACCEPTED", holder));
        holder.btnReject.setOnClickListener(v -> updateOfferStatus(offer, "REJECTED", holder));
    }

    private void updateOfferStatus(Offer offer, String newStatus, ViewHolder holder) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();

        HashMap<String, String> body = new HashMap<>();
        body.put("status", newStatus);

        api.updateOfferStatus(token, offer.getId(), body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    offer.setStatus(newStatus);
                    notifyItemChanged(holder.getAdapterPosition());
                    Toast.makeText(context, "Offer " + newStatus, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() { return offerList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCrop, tvBuyer, tvAmount, tvStatus;
        Button btnAccept, btnReject;
        LinearLayout layoutButtons;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCrop = itemView.findViewById(R.id.tvOfferCrop);
            tvBuyer = itemView.findViewById(R.id.tvBuyerName);
            tvAmount = itemView.findViewById(R.id.tvOfferAmount);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            layoutButtons = itemView.findViewById(R.id.layoutButtons);
        }
    }
}