package com.example.laundryapps.model;

import com.google.gson.annotations.SerializedName;

public class TransaksiDetailResponse {

    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Transaksi data;

    // Getter dan Setter
    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Transaksi getData() {
        return data;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setData(Transaksi data) {
        this.data = data;
    }
}
