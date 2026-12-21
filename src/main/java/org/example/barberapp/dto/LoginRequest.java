package org.example.barberapp.dto;

public class LoginRequest {
    private String email;
    private String contrasena;

    public LoginRequest(){}

    public LoginRequest(String email, String contrasena){
        setEmail(email);
        setContrasena(contrasena);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
