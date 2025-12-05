package com.restaurante.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.text.NumberFormat;
import java.util.Locale;

public class MenuService {

    // --- CORRECCIÓN CLAVE: Se cambia de 'private' a 'public' para que Main.java pueda acceder ---
    public static final NumberFormat FORMATO_MONEDA = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    // Datos originales en formato String (Ahora serán parseados en el constructor)
    private static final List<String> RAW_PLATILLOS = Arrays.asList(
            "Punta de Anca 400gr - 38000",
            "Punta de Anca Ranchera 400gr - 43000",
            "Churrasco 400gr - 36000",
            "Churrasco Ranchero - 40000",
            "Carne Asada 250gr - 20000",
            "Carne Res Ranchera - 32000"
    );
    private static final List<String> RAW_BEBIDAS = Arrays.asList(
            "Aguila - 4500",
            "Poker - 4500",
            "Cola y Pola - 4500",
            "Club Colombia - 5500",
            "Aguila Light - 5500",
            "Gaseosa 350ml - 3500",
            "Jugo Hit - 3500",
            "Agua con gas o sin gas - 3500",
            "H2O - 4500"
    );
    private static final List<String> RAW_ADICIONALES = Arrays.asList(
            "Porción de arroz - 4000",
            "Porción de ensalada - 4000",
            "Porción de arepa con queso - 6000",
            "Porción de chorizo - 6000",
            "Sopa del día - 5000",
            "Porción arepa+chorizo+papa - 8500",
            "Adición de carne - 12500"
    );

    // Listas que contendrán objetos MenuItem
    private final List<Platillo> platillos = new ArrayList<>();
    private final List<Bebida> bebidas = new ArrayList<>();
    private final List<Adicional> adicionales = new ArrayList<>();

    private Scanner sc;

    // --- CLASE BASE PARA TODOS LOS ÍTEMS DEL MENÚ ---
    public static class MenuItem {
        private int id;
        private String nombre;
        private double precio;

        public MenuItem(int id, String nombre, double precio) {
            this.id = id;
            this.nombre = nombre;
            this.precio = precio;
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public double getPrecio() { return precio; }

        @Override
        public String toString() {
            String precioFormat = FORMATO_MONEDA.format(precio);
            return id + ". " + nombre + " - " + precioFormat;
        }
    }

    // --- CLASES ESPECÍFICAS POR CATEGORÍA ---
    public static class Platillo extends MenuItem {
        public Platillo(int id, String nombre, double precio) {
            super(id, nombre, precio);
        }
    }

    public static class Bebida extends MenuItem {
        public Bebida(int id, String nombre, double precio) {
            super(id, nombre, precio);
        }
    }

    public static class Adicional extends MenuItem {
        public Adicional(int id, String nombre, double precio) {
            super(id, nombre, precio);
        }
    }

    public MenuService(Scanner sc) {
        this.sc = sc;
        // Inicializar las listas de objetos al crear el servicio
        initializeMenu();
    }

    /** Método auxiliar para parsear los Strings a objetos MenuItem **/
    private void initializeMenu() {
        int idCounter = 1;

        // 1. Platillos
        for (String item : RAW_PLATILLOS) {
            Object[] parsed = parseMenuItem(item);
            platillos.add(new Platillo(idCounter++, (String)parsed[0], (double)parsed[1]));
        }

        // 2. Bebidas (Reiniciamos el contador de ID para cada categoría si es necesario,
        // o lo continuamos si los IDs deben ser únicos globalmente. Aquí los reiniciaremos)
        idCounter = 1;
        for (String item : RAW_BEBIDAS) {
            Object[] parsed = parseMenuItem(item);
            bebidas.add(new Bebida(idCounter++, (String)parsed[0], (double)parsed[1]));
        }

        // 3. Adicionales
        idCounter = 1;
        for (String item : RAW_ADICIONALES) {
            Object[] parsed = parseMenuItem(item);
            adicionales.add(new Adicional(idCounter++, (String)parsed[0], (double)parsed[1]));
        }
    }

    /** Parsea una cadena "Nombre - Precio" en un array [Nombre, Precio] **/
    private Object[] parseMenuItem(String item) {
        String[] parts = item.split(" - ");
        String nombre = parts[0].trim();
        // El precio está en formato String, lo convertimos a double
        double precio = Double.parseDouble(parts[1].trim());
        return new Object[]{nombre, precio};
    }

    // --- MÉTODOS LIST (Requeridos por crudPedidos en Main.java) ---
    public List<Platillo> listPlatillos() { return platillos; }
    public List<Bebida> listBebidas() { return bebidas; }
    public List<Adicional> listAdicionales() { return adicionales; }


    // --- MÉTODO showMenu ORIGINAL (Ajustado para usar las listas de objetos) ---
    public void showMenu() {
        while (true) {
            System.out.println("\n=== MENÚ PRINCIPAL DEL RESTAURANTE ===");
            System.out.println("1. Platillos");
            System.out.println("2. Bebidas");
            System.out.println("3. Adicionales");
            System.out.println("0. Volver");
            System.out.print("Elige una opción: ");
            String opt = sc.nextLine();
            switch (opt) {
                case "1":
                    printList("PLATILLOS", platillos);
                    break;
                case "2":
                    printList("BEBIDAS", bebidas);
                    break;
                case "3":
                    printList("ADICIONALES", adicionales);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    // Método printList ajustado para trabajar con objetos MenuItem
    private void printList(String title, List<? extends MenuItem> list) {
        System.out.println("\n--- " + title + " ---");
        // Utilizamos el toString() de MenuItem que ya incluye el ID, nombre y precio formateado.
        list.forEach(System.out::println);
        System.out.println();
    }
}