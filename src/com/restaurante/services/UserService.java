package com.restaurante.services;

import com.restaurante.models.Role;
import com.restaurante.models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserService {
    private List<User> users = new ArrayList<>();
    private int nextId = 1;

    public UserService() {
        // Usuarios iniciales con 'nombre' genérico "Usuario"
        createUser("Admin", "admin123", "admin@restaurante.com", Role.ADMINISTRADOR);
        createUser("Cliente", "cliente123", "cliente@restaurante.com", Role.CLIENTE);
        createUser("Empleado", "empleado123", "empleado@restaurante.com", Role.EMPLEADO);
    }

    public User createUser(String nombre, String contraseña, String correo, Role rol) {
        User u = new User(nextId++, nombre, contraseña, correo, rol);
        users.add(u);
        return u;
    }

    public List<User> listUsers() {
        return users;
    }

    public Optional<User> findById(int id) {
        return users.stream().filter(u -> u.getId() == id).findFirst();
    }

    public Optional<User> findByNombre(String nombre) {
        return users.stream().filter(u -> u.getNombre().equalsIgnoreCase(nombre)).findFirst();
    }

    public boolean updateUser(int id, String nombre, String contraseña, String correo, Role rol) {
        Optional<User> opt = findById(id);
        if (opt.isPresent()) {
            User u = opt.get();
            u.setNombre(nombre);
            u.setContraseña(contraseña);
            u.setCorreo(correo);
            u.setRol(rol);
            return true;
        }
        return false;
    }

    public boolean deleteUser(int id) {
        return users.removeIf(u -> u.getId() == id);
    }

    public Optional<User> authenticate(String nombre, String contraseña) {
        return users.stream()
                .filter(u -> u.getNombre().equals(nombre) && u.getContraseña().equals(contraseña))
                .findFirst();
    }
}