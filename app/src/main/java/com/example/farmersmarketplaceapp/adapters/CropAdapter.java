package com.example.farmersmarketplaceapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.activities.CropDetailActivity;
import com.example.farmersmarketplaceapp.models.Crop;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class CropAdapter extends RecyclerView.Adapter<CropAdapter.ViewHolder> {
    private Context context;
    private List<Crop> cropList;

    public CropAdapter(Context context, List<Crop> cropList) {
        this.context = context;
        this.cropList = cropList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_crop, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Crop crop = cropList.get(position);

        // 1. Set Text Data
        holder.tvTitle.setText(crop.getTitle());
        holder.tvPrice.setText("Rs. " + crop.getPrice() + "/kg");
        holder.tvCity.setText(crop.getCity());
        holder.tvFarmerName.setText("Seller: " + crop.getFarmerName());
        holder.tvRating.setText("4.8"); // Placeholder

        // 2. Load Image (Safe Check)
        String imageUrl = "";
        if (crop.getImages() != null && !crop.getImages().isEmpty()) {
            imageUrl = crop.getImages().get(0);
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.imgCrop);
        }

        // 3. Call Button Logic
        holder.btnCall.setOnClickListener(v -> {
            String phone = crop.getFarmerPhone();
            if (phone != null && !phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "No contact info available", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Open Details Page Logic
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CropDetailActivity.class);
            // We pass the whole object instead of individual strings. It's cleaner.
            intent.putExtra("crop_data", crop);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return cropList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPrice, tvCity, tvFarmerName, tvRating;
        ImageView imgCrop;
        MaterialButton btnCall;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvCropTitle);
            tvPrice = itemView.findViewById(R.id.tvPriceBadge);
            tvCity = itemView.findViewById(R.id.tvCropCity);
            imgCrop = itemView.findViewById(R.id.imgCrop);
            tvFarmerName = itemView.findViewById(R.id.tvFarmerName);
            tvRating = itemView.findViewById(R.id.tvRating);
            btnCall = itemView.findViewById(R.id.btnContactBuy);
        }
    }
}