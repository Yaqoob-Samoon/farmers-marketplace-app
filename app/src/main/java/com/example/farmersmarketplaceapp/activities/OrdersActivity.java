package com.example.farmersmarketplaceapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.farmersmarketplaceapp.R;
import com.example.farmersmarketplaceapp.models.Transaction; // ✅ Imported
import com.example.farmersmarketplaceapp.network.ApiClient;
import com.example.farmersmarketplaceapp.network.ApiService;
import com.example.farmersmarketplaceapp.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders); // Ensure this XML exists

        session = new SessionManager(this);
        recyclerView = findViewById(R.id.recyclerViewOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fetchOrders();
    }

    private void fetchOrders() {
        ApiService api = ApiClient.getClient().create(ApiService.class);
        String token = "Bearer " + session.getToken();
        String role = session.getRole();

        Call<List<Transaction>> call;

        // ✅ Logic to switch between Sales and Orders
        if ("farmer".equalsIgnoreCase(role)) {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("My Sales");
            call = api.getMySales(token); // ✅ Fixed: Now defined in ApiService
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("My Orders");
            call = api.getMyOrders(token); // ✅ Fixed: Now defined in ApiService
        }

        call.enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    recyclerView.setAdapter(new OrdersAdapter(response.body()));
                } else {
                    Toast.makeText(OrdersActivity.this, "No orders found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable t) {
                Toast.makeText(OrdersActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- ADAPTER ---
    public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {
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
            holder.tvStatus.setText(t.getStatus().toUpperCase());

            String role = session.getRole();
            holder.tvParty.setText(("farmer".equalsIgnoreCase(role) ? "Buyer: " : "Seller: ") + t.getPartyName());

            if (t.getImages() != null && !t.getImages().isEmpty()) {
                Glide.with(OrdersActivity.this).load(t.getImages().get(0)).into(holder.imgCrop);
            }

            holder.btnCall.setOnClickListener(v -> {
                if (t.getPhone() != null) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + t.getPhone()));
                    startActivity(intent);
                } else {
                    Toast.makeText(OrdersActivity.this, "Phone number not available", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @Override public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvPrice, tvStatus, tvParty;
            ImageView imgCrop, btnCall;
            public ViewHolder(View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvOrderTitle);
                tvPrice = itemView.findViewById(R.id.tvOrderPrice);
                tvStatus = itemView.findViewById(R.id.tvOrderStatus);
                tvParty = itemView.findViewById(R.id.tvOrderParty);
                imgCrop = itemView.findViewById(R.id.imgOrderCrop);
                btnCall = itemView.findViewById(R.id.btnCall);
            }
        }
    }
}