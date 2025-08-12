package com.example.laundryapps.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.laundryapps.R;
import com.example.laundryapps.model.Transaksi;
import com.example.laundryapps.model.TransaksiDetailResponse;
import com.example.laundryapps.model.TransaksiResponse;
import com.example.laundryapps.model.SimpleResponse;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiwayatEditActivity extends AppCompatActivity {

    EditText txtIdTransaksi, txtNoInvoice, txtTanggalTransaksi, txtTanggalAmbil, txtIdMember,
            txtNamaMember, txtJenisLayanan, txtBerat, txtJumlahItems, txtTotal;
    Spinner spinnerStatusTransaksi;
    Button btnUpdateTransaksi;

    ApiInterface apiInterface;
    String idTransaksi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat_edit);

        txtIdTransaksi = findViewById(R.id.txtIdTransaksi);
        txtNoInvoice = findViewById(R.id.txtNoInvoice);
        txtTanggalTransaksi = findViewById(R.id.txtTanggalTransaksi);
        txtTanggalAmbil = findViewById(R.id.txtTanggalAmbil);
        txtIdMember = findViewById(R.id.txtIdMember);
        txtNamaMember = findViewById(R.id.txtNama);
        txtJenisLayanan = findViewById(R.id.txtJenisLayanan);
        txtBerat = findViewById(R.id.txtBerat);
        txtJumlahItems = findViewById(R.id.txtJumlahItems);
        txtTotal = findViewById(R.id.txtTotal);
        spinnerStatusTransaksi = findViewById(R.id.spinnerStatusTransaksi);
        btnUpdateTransaksi = findViewById(R.id.btnUpdateTransaksi);

        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);

        idTransaksi = getIntent().getStringExtra("id_transaksi");
        if (idTransaksi != null) {
            getDetailTransaksi(idTransaksi);
        }

        btnUpdateTransaksi.setOnClickListener(v -> updateStatusTransaksi());
    }

    private void getDetailTransaksi(String id) {
        apiInterface.getTransaksiDetail("Bearer " + getToken(), id).enqueue(new Callback<TransaksiDetailResponse>() {
            @Override
            public void onResponse(Call<TransaksiDetailResponse> call, Response<TransaksiDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    Transaksi t = response.body().getData();
                    if (t != null) {
                        txtIdTransaksi.setText(t.getId_transaksi());
                        txtNoInvoice.setText(t.getNo_invoice());
                        txtTanggalTransaksi.setText(t.getTanggal_transaksi());
                        txtTanggalAmbil.setText(t.getTanggal_ambil());
                        txtIdMember.setText(t.getMember_id_member());
                        txtNamaMember.setText(t.getNama());
                        txtJenisLayanan.setText(t.getLayanan_id_layanan());
                        txtBerat.setText(String.valueOf(t.getBerat()));
                        txtJumlahItems.setText(t.getJumlah_item());
                        txtTotal.setText(String.valueOf(t.getTotal()));
                        setSpinnerSelection(spinnerStatusTransaksi, t.getStatus_transaksi());
                    } else {
                        Toast.makeText(RiwayatEditActivity.this, "Data transaksi tidak ditemukan", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(RiwayatEditActivity.this, "Gagal memuat data transaksi", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TransaksiDetailResponse> call, Throwable t) {
                Toast.makeText(RiwayatEditActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStatusTransaksi() {
        String newStatus = spinnerStatusTransaksi.getSelectedItem().toString();

        Map<String, String> body = new HashMap<>();
        body.put("id", idTransaksi);
        body.put("status_transaksi", newStatus);

        apiInterface.updateStatusTransaksi("Bearer " + getToken(), body)
                .enqueue(new Callback<SimpleResponse>() {
                    @Override
                    public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                            Toast.makeText(RiwayatEditActivity.this, "Status berhasil diperbarui", Toast.LENGTH_SHORT).show();
                            Intent resultIntent = new Intent();
                            resultIntent.putExtra("id_transaksi", idTransaksi);
                            resultIntent.putExtra("status_transaksi_baru", newStatus);
                            setResult(RESULT_OK, resultIntent);

                            finish();
                        } else {
                            Toast.makeText(RiwayatEditActivity.this, "Gagal update status", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<SimpleResponse> call, Throwable t) {
                        Toast.makeText(RiwayatEditActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private String getToken() {
        return getSharedPreferences("laundry_pref", MODE_PRIVATE)
                .getString("token_key", null);
    }
}
