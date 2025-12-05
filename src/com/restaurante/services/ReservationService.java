package com.restaurante.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; // Necesario para el método de filtrado

public class ReservationService {

    public static class Reservation {
        private int id;
        private String clienteNombre;
        private String fecha;
        private int pax;
        private String estado;
        private String tipoEvento; // CAMPO AGREGADO

        // CONSTRUCTOR ACTUALIZADO
        public Reservation(int id, String clienteNombre, String fecha, int pax, String estado, String tipoEvento) {
            this.id = id;
            this.clienteNombre = clienteNombre;
            this.fecha = fecha;
            this.pax = pax;
            this.estado = estado;
            this.tipoEvento = tipoEvento;
        }

        public int getId() {
            return id;
        }

        public String getClienteNombre() {
            return clienteNombre;
        }

        public String getFecha() {
            return fecha;
        }

        public int getPax() {
            return pax;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

        public String getTipoEvento() { // Getter para tipoEvento
            return tipoEvento;
        }

        public void setTipoEvento(String tipoEvento) { // Setter para tipoEvento
            this.tipoEvento = tipoEvento;
        }

        @Override
        public String toString() {
            return "Reservation{" +
                    "id=" + id +
                    ", clienteNombre='" + clienteNombre + '\'' +
                    ", fecha='" + fecha + '\'' +
                    ", pax=" + pax +
                    ", estado='" + estado + '\'' +
                    ", tipoEvento='" + tipoEvento + '\'' + // Incluido en toString
                    '}';
        }
    }

    private List<Reservation> reservations = new ArrayList<>();
    private int nextId = 1;

    // CREATE ACTUALIZADO: Acepta tipoEvento y lo pasa al constructor
    public Reservation create(String clienteNombre, String fecha, int pax, String tipoEvento) {
        Reservation r = new Reservation(nextId++, clienteNombre, fecha, pax, "PENDIENTE", tipoEvento);
        reservations.add(r);
        return r;
    }

    public List<Reservation> list() {
        return reservations;
    }

    // --- MÉTODO AGREGADO PARA EL REPORTE DE CLIENTES ---
    /**
     * Filtra la lista de reservaciones por el nombre del cliente.
     * @param clienteNombre El nombre del cliente logueado (o asociado a la reserva).
     * @return Lista de reservaciones asociadas a ese cliente.
     */
    public List<Reservation> listReservacionesCliente(String clienteNombre) {
        return reservations.stream()
                .filter(r -> r.getClienteNombre().equalsIgnoreCase(clienteNombre))
                .collect(Collectors.toList());
    }
    // ------------------------------------------------

    public Optional<Reservation> findById(int id) {
        return reservations.stream()
                .filter(r -> r.getId() == id)
                .findFirst();
    }

    // UPDATE ACTUALIZADO: Acepta estado y tipoEvento
    public boolean update(int id, String clienteNombre, String fecha, int pax, String estado, String tipoEvento) {
        Optional<Reservation> opt = findById(id);
        if (opt.isPresent()) {
            Reservation r = opt.get();
            r.clienteNombre = clienteNombre;
            r.fecha = fecha;
            r.pax = pax;
            r.estado = estado;
            r.tipoEvento = tipoEvento;
            return true;
        }
        return false;
    }

    public boolean delete(int id) {
        return reservations.removeIf(r -> r.getId() == id);
    }
}