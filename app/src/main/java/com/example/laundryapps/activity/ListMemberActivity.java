package com.example.laundryapps.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.laundryapps.R;
import com.example.laundryapps.adapter.MemberAdapter;
import com.example.laundryapps.model.Member;
import com.example.laundryapps.model.MemberResponse;
import com.example.laundryapps.model.SimpleResponse;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ListMemberActivity extends AppCompatActivity {

    private RecyclerView recyclerMember;
    private MemberAdapter adapter;
    private List<Member> memberList = new ArrayList<>();
    private ApiInterface apiInterface;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_member);

        recyclerMember = findViewById(R.id.recyclerMember);
        recyclerMember.setLayoutManager(new LinearLayoutManager(this));

        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);

        adapter = new MemberAdapter(memberList, new MemberAdapter.OnMemberActionListener() {
            @Override
            public void onEdit(Member member) {
                Intent intent = new Intent(ListMemberActivity.this, MemberEditActivity.class);
                intent.putExtra("member_data", member);
                startActivity(intent);
            }

            @Override
            public void onDelete(Member member) {
                showDeleteConfirmation(member);
            }
        });

        recyclerMember.setAdapter(adapter);
        loadMembersFromApi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMembersFromApi();
    }

    private void loadMembersFromApi() {
        Call<MemberResponse> call = apiInterface.getMembers();
        call.enqueue(new Callback<MemberResponse>() {
            @Override
            public void onResponse(Call<MemberResponse> call, Response<MemberResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    memberList.clear();
                    memberList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(ListMemberActivity.this, "Gagal memuat data member", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MemberResponse> call, Throwable t) {
                Toast.makeText(ListMemberActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteConfirmation(Member member) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Member")
                .setMessage("Yakin ingin menghapus member " + member.getNama() + "?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteMember(member))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteMember(Member member) {
        Call<SimpleResponse> call = apiInterface.deleteMember(member.getId_member());
        call.enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isStatus()) {
                        Toast.makeText(ListMemberActivity.this, "Member berhasil dihapus", Toast.LENGTH_SHORT).show();
                        loadMembersFromApi();
                    } else {
                        Toast.makeText(ListMemberActivity.this, "Gagal menghapus member: " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ListMemberActivity.this, "Gagal menghapus member, response code: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(ListMemberActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}




