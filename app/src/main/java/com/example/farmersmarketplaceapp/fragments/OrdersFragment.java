package com.example.farmersmarketplaceapp.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.models.Transaction;
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersFragment extends Fragment {

    private RecyclerView recyclerView;
    private SessionManager session;
    private View layoutEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Reusing offers layout for list structure
        View view = inflater.inflate(R.layout.fragment_offers, container, false);

        recyclerView = view.findViewById(R.id.recyclerMarket);
        layoutEmpty = view.findViewById(R.id.layoutEmptyOffers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // This screen reuses the offers layout, so give it its own title and empty message
        ((TextView) view.findViewById(R.id.tvHeader)).setText("My orders\nمیرے آرڈرز");
        ((TextView) view.findViewById(R.id.tvEmptyTitle)).setText("No orders yet");
        ((TextView) view.findViewById(R.id.tvEmptyBody)).setText("Orders you place or receive will show up here.");

        session = new SessionManager(getContext());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchOrders();
    }

    private void fetchOrders() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();
        String role = session.getRole().toLowerCase();

        Call<List<Transaction>> call;
        if (role.equals("farmer")) {
            call = api.getMySales(token);
        } else {
            call = api.getMyOrders(token);
        }

        call.enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Transaction> transactions = response.body();
                    if (transactions.isEmpty()) {
                        if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                        recyclerView.setAdapter(new OrdersAdapter(transactions));
                    }
                } else {
                    if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Network Error", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // --- ⭐️ DIALOG: RATE FARMER (For Buyers) ---
    private void showRatingDialog(String transactionId, String farmerId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_rate_farmer, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        TextInputEditText etReview = view.findViewById(R.id.etReview);
        Button btnSubmit = view.findViewById(R.id.btnSubmitRating);
        Button btnCancel = view.findViewById(R.id.btnCancel); // ✅ Handle Cancel Button

        // ✅ 1. Handle "Not Now" (Cancel)
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // 2. Handle Submit
        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String review = etReview.getText() != null ? etReview.getText().toString() : "";

            if (rating < 1) {
                Toast.makeText(getContext(), "Please select stars", Toast.LENGTH_SHORT).show();
                return;
            }
            submitRatingToBackend(transactionId, farmerId, rating, review, dialog);
        });

        dialog.show();
    }

    private void submitRatingToBackend(String transId, String farmerId, float rating, String review, AlertDialog dialog) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();

        HashMap<String, Object> body = new HashMap<>();
        body.put("transaction_id", transId);
        body.put("farmer_id", farmerId);
        body.put("rating", rating); // ✅ FIXED: Send exact float value (don't cast to int)
        body.put("review", review);

        api.submitRating(token, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Rated Successfully! 🎉", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    if (response.code() == 400) {
                        Toast.makeText(getContext(), "You already rated this order.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Failed: " + response.message(), Toast.LENGTH_SHORT).show();
                    }
                    dialog.dismiss();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Connection Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- 📝 DIALOG: UPDATE STATUS (For Farmers) ---
    private void showStatusDialog(String transactionId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_update_status, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        RadioGroup rgStatus = view.findViewById(R.id.rgStatus);
        Button btnUpdate = view.findViewById(R.id.btnUpdateStatus);
        Button btnCancel = view.findViewById(R.id.btnCancelDialog);

        btnUpdate.setOnClickListener(v -> {
            int selectedId = rgStatus.getCheckedRadioButtonId();
            String status = "PENDING";

            if (selectedId == R.id.rbDispatched) status = "DISPATCHED";
            else if (selectedId == R.id.rbCompleted) status = "COMPLETED";
            else if (selectedId == R.id.rbCancelled) status = "CANCELLED";

            updateStatusInBackend(transactionId, status, dialog);
        });

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void updateStatusInBackend(String id, String status, AlertDialog dialog) {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();
        HashMap<String, String> body = new HashMap<>();
        body.put("status", status);

        api.updateTransactionStatus(token, id, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Status Updated!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    fetchOrders();
                } else {
                    Toast.makeText(getContext(), "Failed to update", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Connection Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- 📋 ADAPTER CLASS ---
    class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {
        List<Transaction> list;
        public OrdersAdapter(List<Transaction> list) { this.list = list; }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Transaction t = list.get(position);

            holder.tvTitle.setText(t.getTitle());
            holder.tvPrice.setText("PKR " + t.getAmount());

            // 🎨 Status Logic
            String status = t.getStatus().toUpperCase();
            if (status.equals("COMPLETED")) {
                holder.tvStatus.setText("✅ Done");
                holder.tvStatus.setTextColor(Color.parseColor("#276749"));
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6F0EA")));
            }
            else if (status.equals("DISPATCHED")) {
                holder.tvStatus.setText("🚚 On Way");
                holder.tvStatus.setTextColor(Color.parseColor("#1B4332"));
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E3E9E0")));
            }
            else if (status.equals("CANCELLED")) {
                holder.tvStatus.setText("❌ Cancelled");
                holder.tvStatus.setTextColor(Color.RED);
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F9E5E3")));
            }
            else {
                holder.tvStatus.setText("⏳ Waiting");
                holder.tvStatus.setTextColor(Color.parseColor("#8A6116"));
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FBF1DC")));
            }

            String role = session.getRole().toLowerCase();
            String label = role.equals("farmer") ? "Buyer: " : "Seller: ";
            holder.tvParty.setText(label + t.getPartyName());

            Glide.with(getContext())
                    .load(t.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.imgCrop);

            // Button Action Logic
            if (holder.btnAction != null) {
                holder.btnAction.setVisibility(View.VISIBLE);

                if (role.equals("buyer")) {
                    holder.btnAction.setText("⭐️ Rate");
                    holder.btnAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D9A441")));
                    holder.btnAction.setTextColor(Color.parseColor("#26352A")); // dark text reads better on gold

                    holder.btnAction.setOnClickListener(v -> {
                        if (t.getSellerId() != null) {
                            showRatingDialog(t.getId(), t.getSellerId());
                        } else {
                            Toast.makeText(getContext(), "Seller Info Missing", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    holder.btnAction.setText("📝 Update");
                    holder.btnAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#276749")));
                    holder.btnAction.setTextColor(Color.WHITE);
                    holder.btnAction.setOnClickListener(v -> showStatusDialog(t.getId()));
                }
            }

            holder.btnCall.setOnClickListener(v -> {
                if (t.getPhone() != null && !t.getPhone().isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + t.getPhone()));
                    startActivity(intent);
                } else {
                    Toast.makeText(getContext(), "Phone unavailable", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvPrice, tvStatus, tvParty;
            ImageView imgCrop, btnCall;
            Button btnAction;

            public ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvOrderTitle);
                tvPrice = itemView.findViewById(R.id.tvOrderPrice);
                tvStatus = itemView.findViewById(R.id.tvOrderStatus);
                tvParty = itemView.findViewById(R.id.tvOrderParty);
                imgCrop = itemView.findViewById(R.id.imgOrderCrop);
                btnCall = itemView.findViewById(R.id.btnCall);
                btnAction = itemView.findViewById(R.id.btnAction);
            }
        }
    }
}