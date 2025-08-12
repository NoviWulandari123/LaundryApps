package com.example.laundryapps.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.laundryapps.R;
import com.example.laundryapps.model.Member;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    private List<Member> memberList;
    private OnMemberActionListener listener;

    public interface OnMemberActionListener {
        void onEdit(Member member);
        void onDelete(Member member);
    }

    public MemberAdapter(List<Member> memberList, OnMemberActionListener listener) {
        this.memberList = memberList;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNamaMember, txtIdMember, txtAlamat, txtTelepon, txtPoin;
        ImageView btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNamaMember = itemView.findViewById(R.id.txtNamaMember);
            txtIdMember = itemView.findViewById(R.id.txtIdMember);
            txtAlamat = itemView.findViewById(R.id.txtAlamat);
            txtTelepon = itemView.findViewById(R.id.txtTelepon);
            txtPoin = itemView.findViewById(R.id.txtPoin);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Member member = memberList.get(position);

        holder.txtNamaMember.setText(member.getNama());
        holder.txtIdMember.setText(member.getId_member());
        holder.txtAlamat.setText(member.getAlamat());
        holder.txtTelepon.setText(member.getNo_telepon());
        holder.txtPoin.setText("Poin: " + member.getPoin());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(member);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(member);
        });
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }
}
