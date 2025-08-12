package com.example.laundryapps.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.laundryapps.R;
import com.example.laundryapps.model.*;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;
import com.google.gson.Gson;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransaksiActivity extends AppCompatActivity {

    Spinner spinnerMember, spinnerLayanan, spinnerMetodePembayaran;
    List<Member> memberList = new ArrayList<>();
    List<Layanan> layananList = new ArrayList<>();

    EditText txtBerat, txtDiskon, txtJumlahPakaian, txtTotal, txtTunai, txtKembalian;
    Button btnSimpanTransaksi;

    ApiInterface apiInterface;
    SharedPreferences sharedPreferences;
    ProgressDialog progressDialog;

    private static final String SHARED_PREF_NAME = "laundry_pref";
    private static final String TOKEN_KEY = "token_key";
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaksi);

        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        token = sharedPreferences.getString(TOKEN_KEY, null);

        initView();
        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);
        getMembersFromApi();
        getLayanansFromApi();
        setupMetodePembayaran();

        txtBerat.addTextChangedListener(new SimpleTextWatcher(this::hitungTotal));
        txtTunai.addTextChangedListener(new SimpleTextWatcher(this::hitungKembalian));

        btnSimpanTransaksi.setOnClickListener(v -> simpanTransaksi());
    }

    private void initView() {
        spinnerMember = findViewById(R.id.spinnerMember);
        spinnerLayanan = findViewById(R.id.spinnerLayanan);
        spinnerMetodePembayaran = findViewById(R.id.spinnerMetodePembayaran);
        txtBerat = findViewById(R.id.txtBerat);
        txtDiskon = findViewById(R.id.txtDiskon);
        txtJumlahPakaian = findViewById(R.id.txtJumlahPakaian);
        txtTotal = findViewById(R.id.txtTotal);
        txtTunai = findViewById(R.id.txtTunai);
        txtKembalian = findViewById(R.id.txtKembalian);
        btnSimpanTransaksi = findViewById(R.id.btnSimpanTransaksi);
    }

    private void setupMetodePembayaran() {
        String[] metode = {"Cash", "QRIS"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, metode);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMetodePembayaran.setAdapter(adapter);
    }

    private void getMembersFromApi() {
        apiInterface.getMembers().enqueue(new Callback<MemberResponse>() {
            @Override
            public void onResponse(Call<MemberResponse> call, Response<MemberResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    memberList = response.body().getData();
                    List<String> names = new ArrayList<>();
                    names.add("Pilih Member");
                    for (Member m : memberList)
                        names.add(m.getId_member() + " - " + m.getNama());
                    spinnerMember.setAdapter(new ArrayAdapter<>(TransaksiActivity.this, android.R.layout.simple_spinner_item, names));
                    spinnerMember.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int i, long l) {
                            if (i == 0) {
                                txtDiskon.setText("0");
                            } else {
                                int poin = safeParseInt(memberList.get(i - 1).getPoin());
                                txtDiskon.setText(poin >= 3 ? "30%" : "0");
                            }
                            hitungTotal();
                        }
                        @Override public void onNothingSelected(AdapterView<?> adapterView) {}
                    });
                } else {
                    showToast("Tidak ada data member.");
                }
            }

            @Override public void onFailure(Call<MemberResponse> call, Throwable t) {
                showToast("Gagal mengambil member: " + t.getMessage());
            }
        });
    }

    private void getLayanansFromApi() {
        apiInterface.getLayanans().enqueue(new Callback<LayananResponse>() {
            @Override
            public void onResponse(Call<LayananResponse> call, Response<LayananResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    layananList = response.body().getData();
                    List<String> items = new ArrayList<>();
                    items.add("Pilih Layanan");
                    for (Layanan l : layananList)
                        items.add(l.getJenis_layanan() + " | " + l.getHarga() + " | " + l.getWaktu_pengerjaan() + l.getSatuan_waktu());
                    spinnerLayanan.setAdapter(new ArrayAdapter<>(TransaksiActivity.this, android.R.layout.simple_spinner_item, items));
                    spinnerLayanan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                            hitungTotal();
                        }
                        @Override public void onNothingSelected(AdapterView<?> adapterView) {}
                    });
                } else {
                    showToast("Tidak ada data layanan.");
                }
            }

            @Override public void onFailure(Call<LayananResponse> call, Throwable t) {
                showToast("Gagal mengambil layanan: " + t.getMessage());
            }
        });
    }

    private void hitungTotal() {
        if (spinnerLayanan.getSelectedItemPosition() == 0) {
            txtTotal.setText("0");
            return;
        }
        double berat = safeParseDouble(txtBerat.getText().toString());
        double harga = safeParseDouble(layananList.get(spinnerLayanan.getSelectedItemPosition() - 1).getHarga());
        double totalAwal = berat * harga;
        double diskon = safeParseDouble(txtDiskon.getText().toString().replace("%", ""));
        double totalAkhir = totalAwal - (totalAwal * (diskon / 100));
        txtTotal.setText(String.format("%.0f", totalAkhir));
    }

    private void hitungKembalian() {
        double total = safeParseDouble(txtTotal.getText().toString());
        double tunai = safeParseDouble(txtTunai.getText().toString());
        double kembali = tunai - total;
        txtKembalian.setText(String.format("%.0f", Math.max(kembali, 0)));
    }

    private void simpanTransaksi() {
        if (spinnerMember.getSelectedItemPosition() == 0 || spinnerLayanan.getSelectedItemPosition() == 0) {
            showToast("Pilih Member dan Layanan terlebih dahulu");
            return;
        }
        if (memberList.isEmpty() || layananList.isEmpty()) {
            showToast("Data member/layanan belum siap");
            return;
        }

        String berat = txtBerat.getText().toString();
        String item = txtJumlahPakaian.getText().toString();
        String metodePembayaran = spinnerMetodePembayaran.getSelectedItem().toString();

        if (berat.isEmpty() || item.isEmpty()) {
            showToast("Lengkapi semua inputan");
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("id_member", memberList.get(spinnerMember.getSelectedItemPosition() - 1).getId_member());
        body.put("id_layanan", layananList.get(spinnerLayanan.getSelectedItemPosition() - 1).getId_layanan());
        body.put("berat", berat);
        body.put("jumlah_item", item);
        body.put("metode_pembayaran", metodePembayaran);

        Log.d("BODY_DEBUG", new Gson().toJson(body));
        showProgress(true);


        apiInterface.createTransaksi("Bearer " + token, body).enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                showProgress(false);
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    showToast("Transaksi berhasil!");
                    finish();
                } else {
                    showToast("Gagal menyimpan: ");
                }
            }

            @Override public void onFailure(Call<SimpleResponse> call, Throwable t) {
                showProgress(false);
                showToast("Error: " + t.getMessage());
            }
        });
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private int safeParseInt(String val) {
        try { return Integer.parseInt(val); } catch (Exception e) { return 0; }
    }

    private double safeParseDouble(String val) {
        try { return Double.parseDouble(val); } catch (Exception e) { return 0; }
    }

    private void showProgress(boolean show) {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Menyimpan...");
            progressDialog.setCancelable(false);
        }
        if (show) {
            progressDialog.show();
            btnSimpanTransaksi.setEnabled(false);
        } else {
            progressDialog.dismiss();
            btnSimpanTransaksi.setEnabled(true);
        }
    }

    private static class SimpleTextWatcher implements TextWatcher {
        private final Runnable callback;
        public SimpleTextWatcher(Runnable callback) { this.callback = callback; }
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { callback.run(); }
        @Override public void afterTextChanged(Editable s) {}
    }
}
