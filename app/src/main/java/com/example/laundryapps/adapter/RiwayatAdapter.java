package com.example.laundryapps.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.laundryapps.R;
import com.example.laundryapps.activity.RiwayatEditActivity;
import com.example.laundryapps.model.Transaksi;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RiwayatAdapter extends BaseAdapter {

    private Context context;
    private List<Transaksi> listRiwayat;
    private LayoutInflater inflater;
    private List<Transaksi> originalList;

    public RiwayatAdapter(Context context, List<Transaksi> listRiwayat) {
        this.context = context;
        this.listRiwayat = listRiwayat;
        this.inflater = LayoutInflater.from(context);
        this.originalList = new ArrayList<>(listRiwayat);
    }

    @Override
    public int getCount() {
        return listRiwayat.size();
    }

    @Override
    public Object getItem(int position) {
        return listRiwayat.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_priority_order, parent, false);
        }

        Transaksi transaksi = listRiwayat.get(position);


        TextView txtInvoice = convertView.findViewById(R.id.txtInvoice);
        TextView txtIdTransaksi = convertView.findViewById(R.id.txtIdTransaksi);
        TextView txtStatus = convertView.findViewById(R.id.txtStatus);
        TextView txtNamaMember = convertView.findViewById(R.id.txtNamaMember);
        TextView txtTanggal = convertView.findViewById(R.id.txtTanggalAmbil);
        TextView txtTotalTransaksi = convertView.findViewById(R.id.txtTotalTransaksi);
        ImageView btnEditRiwayat = convertView.findViewById(R.id.btnEditRiwayat);


        txtIdTransaksi.setText("ID Transaksi: " + transaksi.getId_transaksi());
        txtInvoice.setText(transaksi.getNo_invoice());
        txtStatus.setText(transaksi.getStatus_transaksi());
        txtNamaMember.setText("Member: " + transaksi.getMember_id_member() + " - " + transaksi.getNama());
        txtTanggal.setText("Tanggal Ambil: " + transaksi.getTanggal_ambil());
        txtTotalTransaksi.setText("Total: " + formatRupiah(transaksi.getTotal()));


        String status = transaksi.getStatus_transaksi().toLowerCase();
        switch (status) {
            case "baru":
                txtStatus.setBackgroundResource(R.drawable.bg_rounded_status_baru);
                break;
            case "diproses":
                txtStatus.setBackgroundResource(R.drawable.bg_rounded_status_diproses);
                break;
            case "selesai":
                txtStatus.setBackgroundResource(R.drawable.bg_rounded_status_selesai);
                break;
            case "diambil":
                txtStatus.setBackgroundResource(R.drawable.bg_rounded_status_diambil);
                break;
            default:
                txtStatus.setBackgroundResource(R.drawable.bg_rounded_status_baru);
                break;
        }

        btnEditRiwayat.setOnClickListener(v -> {
            Intent intent = new Intent(context, RiwayatEditActivity.class);
            intent.putExtra("id_transaksi", transaksi.getId_transaksi());
            intent.putExtra("no_invoice", transaksi.getNo_invoice());
            intent.putExtra("tanggal_transaksi", transaksi.getTanggal_transaksi());
            intent.putExtra("tanggal_ambil", transaksi.getTanggal_ambil());
            intent.putExtra("nama", transaksi.getNama());
            intent.putExtra("id_member", transaksi.getMember_id_member());
            intent.putExtra("jenis_layanan", transaksi.getLayanan_id_layanan());
            intent.putExtra("berat", transaksi.getBerat());
            intent.putExtra("jumlah_item", transaksi.getJumlah_item());
            intent.putExtra("total", transaksi.getTanggal_transaksi());

            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).startActivityForResult(intent, 1);
            } else {
                context.startActivity(intent);
            }
        });

        return convertView;
    }


    private String formatRupiah(String angka) {
        try {
            double value = Double.parseDouble(angka);
            NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
            return format.format(value);
        } catch (Exception e) {
            return "Rp " + angka;
        }
    }

    public void filter(String keyword){
        keyword = keyword.toLowerCase().trim();
        listRiwayat.clear();

        if (keyword.isEmpty()) {

            listRiwayat.addAll(originalList);
        }else{
            for (Transaksi t : originalList){
                if (t.getId_transaksi().toLowerCase().contains(keyword) || t.getNo_invoice().toLowerCase().contains(keyword)){
                    listRiwayat.add(t);
                }
            }
        }
        notifyDataSetChanged();
    }


}
