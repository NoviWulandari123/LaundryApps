package com.example.laundryapps.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.laundryapps.R;
import com.example.laundryapps.adapter.RiwayatAdapter;
import com.example.laundryapps.model.Transaksi;
import com.example.laundryapps.model.TransaksiResponse;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiwayatTransaksiActivity extends AppCompatActivity {

    ListView listRiwayat;
    EditText etSearch;
    ApiInterface apiInterface;
    String token;
    List<Transaksi> riwayatList;
    RiwayatAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_riwayat);

        listRiwayat = findViewById(R.id.listRiwayat);
        etSearch = findViewById(R.id.etSearch);
        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);

        SharedPreferences sp = getSharedPreferences("laundry_pref", Context.MODE_PRIVATE);
        token = sp.getString("token_key", null);

        loadRiwayatTransaksi();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filter(s.toString());
                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadRiwayatTransaksi() {
        apiInterface.getAllTransaksi("Bearer " + token).enqueue(new Callback<TransaksiResponse>() {
            @Override
            public void onResponse(Call<TransaksiResponse> call, Response<TransaksiResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    riwayatList = response.body().getData();
                    adapter = new RiwayatAdapter(RiwayatTransaksiActivity.this, riwayatList);
                    listRiwayat.setAdapter(adapter);
                } else {
                    Toast.makeText(RiwayatTransaksiActivity.this, "Tidak ada riwayat transaksi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TransaksiResponse> call, Throwable t) {
                Toast.makeText(RiwayatTransaksiActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            String id = data.getStringExtra("id_transaksi");
            String newStatus = data.getStringExtra("status_transaksi_baru");


            for (Transaksi t : riwayatList) {
                if (t.getId_transaksi().equals(id)) {
                    t.setStatus_transaksi(newStatus);
                    break;
                }
            }

            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        }
    }
}
