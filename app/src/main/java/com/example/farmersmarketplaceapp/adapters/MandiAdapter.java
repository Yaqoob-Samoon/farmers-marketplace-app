package com.example.farmersmarketplaceapp.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide; // ✅ Import Glide
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.models.MandiRate;
import java.util.List;

public class MandiAdapter extends RecyclerView.Adapter<MandiAdapter.ViewHolder> {
    private List<MandiRate> list;

    public MandiAdapter(List<MandiRate> list) { this.list = list; }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mandi_rate, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MandiRate rate = list.get(position);
        holder.tvCrop.setText(rate.getCropName());
        holder.tvCity.setText(rate.getCity());

        // ✅ FIXED LOGIC: Handle Double Prices (e.g. "19500 - 19500")
        String priceRange = rate.getPriceRange();

        // Check if the price contains a range separator "-"
        if (priceRange != null && priceRange.contains("-")) {
            String[] parts = priceRange.split("-");
            if (parts.length == 2) {
                String min = parts[0].trim();
                String max = parts[1].trim();

                // If Min Price equals Max Price, show it only once
                if (min.equals(max)) {
                    holder.tvPrice.setText("Rs " + min);
                } else {
                    holder.tvPrice.setText("Rs " + priceRange);
                }
            } else {
                holder.tvPrice.setText("Rs " + priceRange);
            }
        } else {
            // Fallback for normal prices
            holder.tvPrice.setText("Rs " + priceRange);
        }

        // ✅ Load Image dynamically using Glide (KEPT SAME)
        Glide.with(holder.itemView.getContext())
                .load(rate.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery) // Show this while loading
                .error(android.R.drawable.ic_menu_report_image) // Show this if URL fails
                .into(holder.imgCropIcon);

        // Trend Logic (KEPT SAME)
        String trend = rate.getTrend();
        if ("UP".equalsIgnoreCase(trend)) {
            holder.imgTrend.setImageResource(android.R.drawable.arrow_up_float);
            holder.imgTrend.setColorFilter(Color.parseColor("#276749"));
            holder.tvTrend.setText("Rising");
            holder.tvTrend.setTextColor(Color.parseColor("#276749"));
        } else if ("DOWN".equalsIgnoreCase(trend)) {
            holder.imgTrend.setImageResource(android.R.drawable.arrow_down_float);
            holder.imgTrend.setColorFilter(Color.parseColor("#B3261E"));
            holder.tvTrend.setText("Falling");
            holder.tvTrend.setTextColor(Color.parseColor("#B3261E"));
        } else {
            holder.imgTrend.setImageResource(android.R.drawable.ic_menu_crop);
            holder.imgTrend.setColorFilter(Color.GRAY);
            holder.tvTrend.setText("Stable");
            holder.tvTrend.setTextColor(Color.GRAY);
        }
    }

    @Override public int getItemCount() { return list.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCrop, tvCity, tvPrice, tvTrend;
        ImageView imgTrend, imgCropIcon; // ✅ Added imgCropIcon

        public ViewHolder(View itemView) {
            super(itemView);
            tvCrop = itemView.findViewById(R.id.tvMandiCrop);
            tvCity = itemView.findViewById(R.id.tvMandiCity);
            tvPrice = itemView.findViewById(R.id.tvMandiPrice);
            tvTrend = itemView.findViewById(R.id.tvTrendText);
            imgTrend = itemView.findViewById(R.id.imgTrend);

            // ✅ BIND the new ImageView (from your XML)
            imgCropIcon = itemView.findViewById(R.id.imgCropIcon);
        }
    }
}