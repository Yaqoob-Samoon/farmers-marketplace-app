package com.example.farmersmarketplaceapp.adapters;

import android.content.res.ColorStateList;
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

        // Price: "Rs 19,500", or "Rs 19,000 – 19,500" when min and max differ
        String priceRange = rate.getPriceRange();
        if (priceRange != null && priceRange.contains("-")) {
            String[] parts = priceRange.split("-");
            String min = withCommas(parts[0].trim());
            String max = parts.length > 1 ? withCommas(parts[1].trim()) : min;
            holder.tvPrice.setText(min.equals(max) ? "Rs " + min : "Rs " + min + " – " + max);
        } else {
            holder.tvPrice.setText("Rs " + withCommas(priceRange));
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
            holder.layoutTrend.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6F0EA")));
        } else if ("DOWN".equalsIgnoreCase(trend)) {
            holder.imgTrend.setImageResource(android.R.drawable.arrow_down_float);
            holder.imgTrend.setColorFilter(Color.parseColor("#B3261E"));
            holder.tvTrend.setText("Falling");
            holder.tvTrend.setTextColor(Color.parseColor("#B3261E"));
            holder.layoutTrend.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F9E5E3")));
        } else {
            holder.imgTrend.setImageResource(android.R.drawable.ic_menu_crop);
            holder.imgTrend.setColorFilter(Color.parseColor("#66756B"));
            holder.tvTrend.setText("Steady");
            holder.tvTrend.setTextColor(Color.parseColor("#66756B"));
            holder.layoutTrend.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3E9E0")));
        }
    }

    // "19500" -> "19,500"; leaves anything that isn't a number unchanged
    private String withCommas(String number) {
        if (number == null) return "";
        try {
            double value = Double.parseDouble(number.replace(",", ""));
            return String.format(java.util.Locale.US, "%,d", Math.round(value));
        } catch (NumberFormatException e) {
            return number;
        }
    }

    @Override public int getItemCount() { return list.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCrop, tvCity, tvPrice, tvTrend;
        ImageView imgTrend, imgCropIcon; // ✅ Added imgCropIcon
        View layoutTrend; // the pill behind the trend, coloured to match

        public ViewHolder(View itemView) {
            super(itemView);
            tvCrop = itemView.findViewById(R.id.tvMandiCrop);
            tvCity = itemView.findViewById(R.id.tvMandiCity);
            tvPrice = itemView.findViewById(R.id.tvMandiPrice);
            tvTrend = itemView.findViewById(R.id.tvTrendText);
            imgTrend = itemView.findViewById(R.id.imgTrend);

            // ✅ BIND the new ImageView (from your XML)
            imgCropIcon = itemView.findViewById(R.id.imgCropIcon);
            layoutTrend = itemView.findViewById(R.id.layoutTrend);
        }
    }
}