package com.restaurante.models;

public class User {
    private int id;
    private String nombre;
    private String contraseña; // Cambiado de 'password' a 'contraseña'
    private String correo;
    private Role rol;        // Cambiado de 'role' a 'rol'

    // CONSTRUCTOR ACTUALIZADO
    public User(int id, String nombre, String contraseña, String correo, Role rol) {
        this.id = id;
        this.nombre = nombre;
        this.contraseña = contraseña;
        this.correo = correo;
        this.rol = rol;
    }

    // Getters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getContraseña() { return contraseña; } // Getter actualizado
    public String getCorreo() { return correo; }
    public Role getRol() { return rol; } // Getter actualizado

    // Setters
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setContraseña(String contraseña) { this.contraseña = contraseña; } // Setter actualizado
    public void setCorreo(String correo) { this.correo = correo; }
    public void setRol(Role rol) { this.rol = rol; } // Setter actualizado

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", correo='" + correo + '\'' +
                ", rol=" + rol +
                '}';
    }
}