package com.example.laundryapps.model;

public class Transaksi {
    private String id_transaksi;
    private String no_invoice;
    private String tanggal_transaksi;
    private String tanggal_ambil;
    private String berat;
    private String total;
    private String diskon;
    private String metode_pembayaran;
    private String status_transaksi;
    private String jumlah_item;
    private String member_id_member;
    private String layanan_id_layanan;
    private String user_id_user;
    private String nama;

    public String getId_transaksi() {
        return id_transaksi;
    }

    public String getNo_invoice(){
        return no_invoice;
    }

    public String getTanggal_transaksi() {
        return tanggal_transaksi;
    }

    public String getTanggal_ambil() {
        return tanggal_ambil;
    }

    public String getBerat() {
        return berat;
    }

    public String getTotal() {
        return total;
    }

    public String getDiskon() {
        return diskon;
    }

    public String getMetode_pembayaran() {
        return metode_pembayaran;
    }

    public String getStatus_transaksi() {
        return status_transaksi;
    }

    public String getJumlah_item() {
        return jumlah_item;
    }

    public String getMember_id_member() {
        return member_id_member;
    }

    public String getLayanan_id_layanan() {
        return layanan_id_layanan;
    }

    public String getUser_id_user() {
        return user_id_user;
    }

    public String getNama(){
        return nama;
    }


    //Setter
    public void setStatus_transaksi(String status_transaksi) {
        this.status_transaksi = status_transaksi;
    }




}
