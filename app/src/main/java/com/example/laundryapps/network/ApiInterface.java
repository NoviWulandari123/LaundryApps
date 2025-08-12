package com.example.laundryapps.network;

import com.example.laundryapps.model.LayananResponse;
import com.example.laundryapps.model.LoginResponse;


import com.example.laundryapps.model.Member;
import com.example.laundryapps.model.MemberResponse;
import com.example.laundryapps.model.SimpleResponse;
import com.example.laundryapps.model.TransaksiDetailResponse;
import com.example.laundryapps.model.TransaksiResponse;
import com.example.laundryapps.model.Layanan;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;

public interface ApiInterface {
    @POST("auth/login")
    Call<LoginResponse> loginUser(@Body HashMap<String, String> body);


    @GET("member")
    Call<MemberResponse> getMembers();

    @POST("member")
    Call<SimpleResponse> createMember(
            @Body Map<String, String> body
    );

    @PUT("member")
    Call<SimpleResponse> updateMember(
            @Body Map<String, String> body
    );

    @FormUrlEncoded
    @HTTP(method = "DELETE", path = "member", hasBody = true)
    Call<SimpleResponse> deleteMember(@Field("id_member") String idMember);


    @GET("layanan")
    Call<LayananResponse> getLayanans();





    @GET("transaksi")
    Call<TransaksiResponse> getAllTransaksi(@Header("Authorization") String token);

    @GET("transaksi")
    Call<TransaksiResponse> getTransaksiById(@Header("Authorization") String token, @Query("id") String idTransaksi);

    @GET("transaksi")
    Call<TransaksiDetailResponse> getTransaksiDetail(@Header("Authorization") String token, @Query("id") String idTransaksi);


    @POST("transaksi")
    Call<SimpleResponse> createTransaksi(
            @Header("Authorization") String authHeader,
            @Body Map<String, String> body
    );

    @PUT("transaksi")
    Call<SimpleResponse> updateStatusTransaksi(
            @Header("Authorization") String token,
            @Body Map<String, String> body
    );


    @DELETE("transaksi")
    Call<SimpleResponse> deleteTransaksi(@Query("id") String idTransaksi);

    @GET("transaksi/priority")
    Call<TransaksiResponse> getPriorityOrder(@Header("Authorization") String token);


}
