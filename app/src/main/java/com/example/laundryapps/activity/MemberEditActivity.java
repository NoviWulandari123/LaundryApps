package com.example.laundryapps.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.laundryapps.R;
import com.example.laundryapps.model.Member;
import com.example.laundryapps.model.MemberResponse;
import com.example.laundryapps.model.SimpleResponse;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MemberEditActivity extends AppCompatActivity {

    private EditText txtIdMember, txtNama, txtAlamat, txtNoTelepon;
    private Button btnSimpan;
    private ApiInterface apiInterface;

    private List<Member> memberList = new ArrayList<>();

    private boolean isEditMode = false;
    private Member memberToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_form_edit);

        txtIdMember = findViewById(R.id.txtIdMember);
        txtNama = findViewById(R.id.txtNama);
        txtAlamat = findViewById(R.id.txtAlamat);
        txtNoTelepon = findViewById(R.id.txtNoTelepon);
        btnSimpan = findViewById(R.id.btnSimpanMember);

        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);

        if (getIntent().hasExtra("member_data")) {
            memberToEdit = (Member) getIntent().getSerializableExtra("member_data");
            isEditMode = true;
            tampilkanDataMember(memberToEdit);
        } else {
            loadMembersAndGenerateId();
        }

        btnSimpan.setOnClickListener(v -> {
            if (isEditMode) {
                updateMember();
            } else {
                simpanDataMember();
            }
        });

        findViewById(R.id.btnLihatDaftar).setOnClickListener(v -> {
            startActivity(new Intent(MemberEditActivity.this, ListMemberActivity.class));
        });
    }

    private void tampilkanDataMember(Member member) {
        txtIdMember.setText(member.getId_member());
        txtNama.setText(member.getNama());
        txtAlamat.setText(member.getAlamat());
        txtNoTelepon.setText(member.getNo_telepon());

        txtIdMember.setEnabled(false);
    }

    private void updateMember() {
        String id = txtIdMember.getText().toString().trim();
        String nama = txtNama.getText().toString().trim();
        String alamat = txtAlamat.getText().toString().trim();
        String noTelp = txtNoTelepon.getText().toString().trim();

        if (nama.isEmpty() || alamat.isEmpty() || noTelp.isEmpty()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("id_member", id);
        body.put("nama", nama);
        body.put("alamat", alamat);
        body.put("no_telepon", noTelp);

        Call<SimpleResponse> call = apiInterface.updateMember(body);
        call.enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    Toast.makeText(MemberEditActivity.this, "Member berhasil diupdate", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(MemberEditActivity.this, "Gagal mengupdate member", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(MemberEditActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void loadMembersAndGenerateId() {
        Call<MemberResponse> call = apiInterface.getMembers();
        call.enqueue(new Callback<MemberResponse>() {
            @Override
            public void onResponse(Call<MemberResponse> call, Response<MemberResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    memberList.clear();
                    memberList.addAll(response.body().getData());
                    txtIdMember.setText(generateNewIdMember());
                } else {
                    Toast.makeText(MemberEditActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
                    txtIdMember.setText("M001");
                }
            }

            @Override
            public void onFailure(Call<MemberResponse> call, Throwable t) {
                Toast.makeText(MemberEditActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                txtIdMember.setText("M001");
            }
        });
    }

    private String generateNewIdMember() {
        if (memberList.isEmpty()) {
            return "M001";
        } else {
            int maxNumber = 0;
            for (Member m : memberList) {
                try {
                    String id = m.getId_member();
                    int num = Integer.parseInt(id.substring(1));
                    if (num > maxNumber) maxNumber = num;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return String.format("M%03d", maxNumber + 1);
        }
    }

    private void simpanDataMember() {
        String id = txtIdMember.getText().toString().trim();
        String nama = txtNama.getText().toString().trim();
        String alamat = txtAlamat.getText().toString().trim();
        String noTelp = txtNoTelepon.getText().toString().trim();

        if (nama.isEmpty() || alamat.isEmpty() || noTelp.isEmpty()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("id_member", id);
        body.put("nama", nama);
        body.put("alamat", alamat);
        body.put("no_telepon", noTelp);

        Call<SimpleResponse> call = apiInterface.createMember(body);
        call.enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    txtNama.setText("");
                    txtAlamat.setText("");
                    txtNoTelepon.setText("");
                    loadMembersAndGenerateId();

                    Toast.makeText(MemberEditActivity.this, "Member berhasil disimpan", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MemberEditActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();

                } else {
                    Toast.makeText(MemberEditActivity.this, "Gagal menyimpan member", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(MemberEditActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
