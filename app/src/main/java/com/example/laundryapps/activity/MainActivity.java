package com.example.laundryapps.activity;



import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.example.laundryapps.R;
import com.example.laundryapps.adapter.PriorityOrderAdapter;
import com.example.laundryapps.model.Transaksi;
import com.example.laundryapps.model.TransaksiResponse;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    CardView btnTransaksi, btnMember, btnListMember, btnRiwayat;
    TextView txtUsername, txtKosong;
    ImageView imageProfile;
    ListView listView;

    ApiInterface apiInterface;
    SharedPreferences sharedPreferences;
    String token;

    List<Transaksi> transaksiList;

    private static final String SHARED_PREF_NAME = "laundry_pref";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        txtUsername = findViewById(R.id.txtUsername);
        imageProfile = findViewById(R.id.imageProfile);
        btnTransaksi = findViewById(R.id.btnTransaksi);
        btnMember = findViewById(R.id.btnMember);
        btnRiwayat = findViewById(R.id.btnRiwayat);
        btnListMember = findViewById(R.id.btnListMember);
        listView = findViewById(R.id.list);
        txtKosong = findViewById(R.id.txtKosong);




        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        token = sharedPreferences.getString("token_key", null);

        String imagePath = sharedPreferences.getString("FOTO_USER", "");
        String fullImageUrl = "http://10.0.2.2/projekci/uploads/" + imagePath;

        Glide.with(this)
                .load(fullImageUrl)
                .placeholder(R.mipmap.ic_baseline_person_24)
                .error(R.drawable.ic_baseline_error_outline_24)
                .circleCrop()
                .into(imageProfile);

        String username = sharedPreferences.getString("NAMA_USER", "User");
        txtUsername.setText(username);


        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);


        btnTransaksi.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TransaksiActivity.class)));
        btnMember.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, MemberActivity.class)));
        btnListMember.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ListMemberActivity.class)));
        btnRiwayat.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, RiwayatTransaksiActivity.class)));

        loadPriorityOrder();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPriorityOrder();
    }

    private void loadPriorityOrder() {
        apiInterface.getPriorityOrder("Bearer " + token).enqueue(new Callback<TransaksiResponse>() {
            @Override
            public void onResponse(Call<TransaksiResponse> call, Response<TransaksiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    transaksiList = response.body().getData();

                    if (transaksiList.isEmpty()){
                        txtKosong.setVisibility(View.VISIBLE);
                        listView.setVisibility(View.GONE);
                    }else{
                        txtKosong.setVisibility(View.GONE);
                        listView.setVisibility(View.VISIBLE);
                        PriorityOrderAdapter adapter = new PriorityOrderAdapter(MainActivity.this, transaksiList);
                        listView.setAdapter(adapter);
                    }

                } else {
                    txtKosong.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<TransaksiResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
