package com.restaurante.services;

import java.util.List;
import java.text.NumberFormat;
// Importamos OrderService para obtener el formato de moneda y la lista de pedidos

public class BillingService {

    private final OrderService orderService;

    public BillingService(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Calcula y muestra el total de ventas (facturación) basado en todos los pedidos.
     * Utiliza el formato de moneda expuesto por OrderService.
     */
    public void listVentas() {
        // Obtenemos el formato de moneda desde OrderService
        NumberFormat formatoMoneda = OrderService.getFORMATO_MONEDA();

        List<OrderService.Pedido> pedidos = orderService.list();

        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos registrados para calcular las ventas.");
            return;
        }

        double totalVentas = 0.0;

        System.out.println("\n--- REGISTRO DE VENTAS DETALLADO (Basado en Pedidos) ---");

        // Mostrar cada pedido y acumular el total
        for (OrderService.Pedido pedido : pedidos) {
            totalVentas += pedido.getPrecio();

            String precioFormateado = formatoMoneda.format(pedido.getPrecio());

            System.out.println(String.format("ID %d | Cliente: %s | Total: %s | Descripción: %s",
                    pedido.getId(), // Usamos getId() si es público, o asumimos que el campo 'id' es accesible
                    pedido.getCliente(),
                    precioFormateado,
                    pedido.getDescripcion()));
        }

        // Mostrar el total general
        String totalFormateado = formatoMoneda.format(totalVentas);
        System.out.println("----------------------------------------------------------");
        System.out.println("TOTAL ACUMULADO DE VENTAS: " + totalFormateado);
        System.out.println("----------------------------------------------------------");
    }
}