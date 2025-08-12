package com.example.laundryapps.model;

import java.util.List;

public class MemberResponse {
    private boolean status;
    private List<Member> data;

    public boolean isStatus() {
        return status;
    }

    public List<Member> getData() {
        return data;
    }
}
