package com.example.laundryapps.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.laundryapps.R;
import com.example.laundryapps.model.LoginResponse;
import com.example.laundryapps.network.ApiClient;
import com.example.laundryapps.network.ApiInterface;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    EditText txtUsername, txtPassword;
    Button btnLogin;
    ApiInterface apiInterface;
    SharedPreferences sharedPreferences;

    private static final String SHARED_PREF_NAME = "laundry_pref";
    private static final String TOKEN_KEY = "token_key";

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        txtUsername = findViewById(R.id.txtUsername);
        txtPassword = findViewById(R.id.txtPassword);
        btnLogin = findViewById(R.id.btnLogin);

        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);
        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);

        btnLogin.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                doLogin();
            }
        });

    }

    private void doLogin(){
        String username = txtUsername.getText().toString();
        String password = txtPassword.getText().toString();

        if(username.isEmpty() || password.isEmpty()){
            Toast.makeText(this, "Username dan Password tidak boleh kosong", Toast.LENGTH_LONG).show();
            return;
        }


        HashMap<String, String> requestBody = new HashMap<>();
        requestBody.put("username", username);
        requestBody.put("password", password);

        Call<LoginResponse> call = apiInterface.loginUser(requestBody);
        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null){
                    if (response.body().isStatus()){
                        String token = response.body().getToken();
                        String username = response.body().getData_user().getUsername();
                        String image = response.body().getData_user().getImage();
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString(TOKEN_KEY, token);
                        editor.putString("NAMA_USER", username);
                        editor.putString("FOTO_USER", image);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Login Berhasil", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("username", username);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Login Gagal: " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Response Gagal", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
