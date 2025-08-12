package com.example.laundryapps.model;

import java.util.List;

public class LayananResponse {
    private boolean status;
    private List<Layanan> data;

    public boolean isStatus() {
        return status;
    }

    public List<Layanan> getData() {
        return data;
    }
}