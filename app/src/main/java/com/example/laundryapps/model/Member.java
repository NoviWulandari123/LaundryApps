package com.example.laundryapps.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Member implements Serializable {

    @SerializedName("id_member")
    private String id_member;

    @SerializedName("nama")
    private String nama;

    @SerializedName("alamat")
    private String alamat;

    @SerializedName("no_telepon")
    private String no_telepon;

    @SerializedName("poin")
    private String poin;

    // Constructor
    public Member(String id_member, String nama, String alamat, String no_telepon, String poin) {
        this.id_member = id_member;
        this.nama = nama;
        this.alamat = alamat;
        this.no_telepon = no_telepon;
        this.poin = poin;
    }

    // Getter
    public String getId_member() {
        return id_member;
    }

    public String getNama() {
        return nama;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getNo_telepon() {
        return no_telepon;
    }

    public String getPoin() {
        return poin;
    }

    // (Opsional) Setter kalau kamu butuh mengubah nilai field
    public void setId_member(String id_member) {
        this.id_member = id_member;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setNo_telepon(String no_telepon) {
        this.no_telepon = no_telepon;
    }

    public void setPoin(String poin) {
        this.poin = poin;
    }
}
