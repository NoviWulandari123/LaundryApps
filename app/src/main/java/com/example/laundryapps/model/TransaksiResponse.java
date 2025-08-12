package com.example.laundryapps.model;

import java.util.List;

public class TransaksiResponse {
    private boolean status;
    private List<Transaksi> data;

    public boolean isStatus() {
        return status;
    }

    public List<Transaksi> getData() {
        return data;
    }
}
