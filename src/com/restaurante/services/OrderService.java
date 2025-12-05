package com.restaurante.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.text.NumberFormat; // Necesario para el formato de moneda
import java.util.Optional;

public class OrderService {

    // Configurar el formato de moneda para Colombia (Español, Colombia)
    private static final NumberFormat FORMATO_MONEDA = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    // --- NUEVO MÉTODO AGREGADO ---
    /**
     * Permite a otras clases acceder al formato de moneda configurado.
     */
    public static NumberFormat getFORMATO_MONEDA() {
        return FORMATO_MONEDA;
    }
    // ----------------------------

    public static class Pedido {
        // Los campos están package-private, lo cual es aceptable ya que OrderService está en el mismo paquete.
        int id;
        String cliente;
        String descripcion;
        double precio;

        public Pedido(int id, String cliente, String descripcion, double precio) {
            this.id = id;
            this.cliente = cliente;
            this.descripcion = descripcion;
            this.precio = precio;
        }

        // --- MÉTODOS GETTER AÑADIDOS para el acceso desde Main.java ---
        public int getId() { return id; }
        public String getCliente() { return cliente; }
        public String getDescripcion() { return descripcion; }
        public double getPrecio() { return precio; }
        // -----------------------------------------------------------

        @Override
        public String toString() {
            // Formatear el precio a Pesos Colombianos antes de imprimir
            String precioFormateado = FORMATO_MONEDA.format(this.precio);

            return "Pedido{" +
                    "id=" + id +
                    ", cliente='" + cliente + '\'' +
                    ", descripcion='" + descripcion + '\'' +
                    ", precio='" + precioFormateado + '\'' + // Usamos el precio formateado
                    '}';
        }
    }

    private List<Pedido> pedidos = new ArrayList<>();
    private int nextId = 1;

    public Pedido create(String cliente, String descripcion, double precio) {
        Pedido p = new Pedido(nextId++, cliente, descripcion, precio);
        pedidos.add(p);
        return p;
    }

    public List<Pedido> list() { return pedidos; }

    public Optional<Pedido> findById(int id) {
        return pedidos.stream().filter(p -> p.id == id).findFirst();
    }

    public boolean update(int id, String cliente, String descripcion, double precio) {
        Optional<Pedido> opt = findById(id);
        if (opt.isPresent()) {
            Pedido p = opt.get();
            p.cliente = cliente;
            p.descripcion = descripcion;
            p.precio = precio;
            return true;
        }
        return false;
    }

    public boolean delete(int id) {
        return pedidos.removeIf(p -> p.id == id);
    }
}