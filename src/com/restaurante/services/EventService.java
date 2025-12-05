package com.restaurante.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventService {
    public static class Evento {
        int id;
        String nombre; // Corresponde a 'Titulo'
        String fecha;
        String descripcion;
        String local; // Nuevo campo para 'Local'

        public Evento(int id, String nombre, String fecha, String descripcion, String local) {
            this.id = id;
            this.nombre = nombre;
            this.fecha = fecha;
            this.descripcion = descripcion;
            this.local = local;
        }

        @Override
        public String toString() {
            return "Evento{" +
                    "id=" + id +
                    ", nombre='" + nombre + '\'' +
                    ", fecha='" + fecha + '\'' +
                    ", descripcion='" + descripcion + '\'' +
                    ", local='" + local + '\'' + // Incluido 'local'
                    '}';
        }

        // --- CORRECCIÓN CLAVE: Método getTitulo() debe devolver el nombre ---
        public String getTitulo() {
            return this.nombre;
        }
    }

    private List<Evento> eventos = new ArrayList<>();
    private int nextId = 1;

    // MÉTODO CREATE ACTUALIZADO para recibir 'local'
    public Evento create(String nombre, String fecha, String descripcion, String local) {
        Evento e = new Evento(nextId++, nombre, fecha, descripcion, local);
        eventos.add(e);
        return e;
    }

    public List<Evento> list() { return eventos; }

    public Optional<Evento> findById(int id) {
        return eventos.stream().filter(e -> e.id == id).findFirst();
    }

    // MÉTODO UPDATE ACTUALIZADO para recibir y asignar 'local'
    public boolean update(int id, String nombre, String fecha, String descripcion, String local) {
        Optional<Evento> opt = findById(id);
        if (opt.isPresent()) {
            Evento e = opt.get();
            e.nombre = nombre;
            e.fecha = fecha;
            e.descripcion = descripcion;
            e.local = local; // Asignación de 'local'
            return true;
        }
        return false;
    }

    public boolean delete(int id) {
        return eventos.removeIf(e -> e.id == id);
    }
}