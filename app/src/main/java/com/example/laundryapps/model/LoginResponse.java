package com.example.laundryapps.model;

public class LoginResponse {
    private boolean status;
    private String message;
    private String token;
    private DataUser data_user;

    public boolean isStatus(){
        return status;
    }

    public String getMessage(){
        return message;
    }

    public String getToken(){
        return token;
    }

    public DataUser getData_user() {
        return data_user;
    }

    public static class DataUser {
        private String id_user;
        private String username;
        private String email;
        private String image;
        private String role;

        public String getId_user() {
            return id_user;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public String getImage() {
            return image;
        }

        public String getRole() {
            return role;
        }
    }
}
