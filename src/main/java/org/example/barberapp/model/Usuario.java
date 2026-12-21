package org.example.barberapp.model;

public class Usuario {
    private Long id;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String contrasena;
    private Rol rol;

    public Usuario(Long id, String nombre, String apellidos, String email, String telefono, Rol rol){
        setId(id);
        setNombre(nombre);
        setApellidos(apellidos);
        setEmail(email);
        setTelefono(telefono);
        setRol(rol);
    }

    public Usuario(Long id, String nombre, String apellidos, String email, String telefono,
                   String contrasena, Rol rol){
        setId(id);
        setNombre(nombre);
        setApellidos(apellidos);
        setEmail(email);
        setTelefono(telefono);
        setContrasena(contrasena);
        setRol(rol);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
