package com.restaurante;

import com.restaurante.models.Role;
import com.restaurante.models.User;
import com.restaurante.services.*;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static Scanner sc = new Scanner(System.in);
    private static UserService userService = new UserService();
    private static EventService eventService = new EventService();
    private static ReservationService reservationService = new ReservationService();
    private static OrderService orderService = new OrderService();
    private static BillingService billingService = new BillingService(orderService);
    private static MenuService menuService = new MenuService(sc);

    public static void main(String[] args) {
        System.out.println("=== BIENVENIDO AL SISTEMA DEL RESTAURANTE ===");
        while (true) {
            // LOGIN: Pide "Usuario"
            System.out.print("\nUsuario: ");
            String nombre = sc.nextLine().trim();

            System.out.print("Contraseña: ");
            String contraseña = sc.nextLine().trim();

            Optional<User> logged = userService.authenticate(nombre, contraseña);
            if (logged.isPresent()) {
                User u = logged.get();
                System.out.println("Bienvenido " + u.getNombre() + " - Rol: " + u.getRol());
                showMenuByRole(u);
            } else {
                System.out.println("Credenciales incorrectas. Intenta nuevamente.");
            }
            System.out.print("¿Deseas salir del sistema por completo? (s/n): ");
            String salir = sc.nextLine();
            if (salir.equalsIgnoreCase("s")) {
                System.out.println("Saliendo. Hasta luego.");
                break;
            }
        }
    }

    // Pasa el objeto 'user' a los menús correspondientes
    private static void showMenuByRole(User user) {
        switch (user.getRol()) {
            case ADMINISTRADOR:
                menuAdministrador(user);
                break;
            case CLIENTE:
                menuCliente(user);
                break;
            case EMPLEADO:
                menuEmpleado();
                break;
        }
    }

    // ADMIN: Recibe el objeto 'user' para pasarlo a crudReservaciones
    private static void menuAdministrador(User user) {
        while (true) {
            System.out.println("\n--- MENU ADMINISTRADOR ---");
            System.out.println("1. Usuarios");
            System.out.println("2. Eventos");
            System.out.println("3. Reservaciones");
            System.out.println("4. Pedidos");
            System.out.println("5. Facturación (Ver Ventas)");
            System.out.println("6. Ver Menú");
            System.out.println("0. Salir");
            System.out.print("Elige: ");
            String opt = sc.nextLine();
            switch (opt) {
                case "1":
                    crudUsuarios();
                    break;
                case "2":
                    crudEventos();
                    break;
                case "3":
                    crudReservaciones(user);
                    break;
                case "4":
                    crudPedidos();
                    break;
                case "5":
                    billingService.listVentas();
                    break;
                case "6":
                    menuService.showMenu();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    // CLIENTE
    private static void menuCliente(User user) {
        while (true) {
            System.out.println("\n--- MENU CLIENTE ---");
            System.out.println("1. Reservaciones");
            System.out.println("2. Ver Menú");
            System.out.println("0. Salir");
            System.out.print("Elige: ");
            String opt = sc.nextLine();
            switch (opt) {
                case "1":
                    // permitir crear / listar reservas - cliente solo crea y ve las suyas
                    System.out.println("1. Crear reservación");
                    System.out.println("2. Ver mis reservaciones");
                    System.out.print("Elige: ");
                    String o = sc.nextLine();
                    if (o.equals("1")) {
                        String nombre = user.getNombre();

                        // MODIFICACIÓN: LÓGICA DE EVENTO ESPECIAL CON LISTA
                        System.out.print("¿Tiene algún evento en especial? (SI/NO): ");
                        String tieneEvento = sc.nextLine().toUpperCase();
                        String tipoEvento = "";

                        if (tieneEvento.equals("SI")) {
                            System.out.println("\n--- EVENTOS DISPONIBLES ---");
                            // Muestra la lista de eventos creados (CORREGIDO: getTitulo() en lugar de getNombre())
                            eventService.list().forEach(e -> System.out.println(" - " + e.getTitulo()));
                            System.out.print("Ingrese el nombre del evento de la lista o escriba uno nuevo/personalizado: ");
                            tipoEvento = sc.nextLine();
                        }

                        System.out.print("Fecha (YYYY-MM-DD HH:MM): ");
                        String fecha = sc.nextLine();
                        System.out.print("PAX (número personas): ");
                        int pax = Integer.parseInt(sc.nextLine());

                        reservationService.create(nombre, fecha, pax, tipoEvento);
                        System.out.println("Reservación creada con estado PENDIENTE.");
                    } else if (o.equals("2")) {
                        // Filtro para mostrar solo las reservas del cliente logeado
                        System.out.println("\n--- MIS RESERVACIONES ---");
                        List<ReservationService.Reservation> list = reservationService.list();
                        list.stream()
                                .filter(r -> r.getClienteNombre().equalsIgnoreCase(user.getNombre()))
                                .forEach(System.out::println);
                    } else {
                        System.out.println("Opción inválida.");
                    }
                    break;
                case "2":
                    menuService.showMenu();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    // EMPLEADO
    private static void menuEmpleado() {
        while (true) {
            System.out.println("\n--- MENU EMPLEADO ---");
            System.out.println("1. Eventos");
            System.out.println("2. Reservaciones");
            System.out.println("3. Pedidos");
            System.out.println("4. Facturación (Ver Ventas)"); // <--- NUEVA DESCRIPCIÓN
            System.out.println("5. Ver Menú");
            System.out.println("0. Salir");
            System.out.print("Elige: ");
            String opt = sc.nextLine();
            switch (opt) {
                case "1":
                    crudEventos();
                    break;
                case "2":
                    crudReservacionesEmpleado();
                    break;
                case "3":
                    crudPedidos();
                    break;
                case "4":
                    // --- Llama al reporte de ventas basado en pedidos ---
                    billingService.listVentas();
                    break;
                case "5":
                    menuService.showMenu();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    // EMPLEADO: solo listar y actualizar el estado
    private static void crudReservacionesEmpleado() {
        while (true) {
            System.out.println("\n--- GESTIÓN RESERVACIONES EMPLEADO ---");
            System.out.println("1. Listar todas las reservaciones");
            System.out.println("2. Actualizar estado de reservación");
            System.out.println("0. Volver");
            System.out.print("Elige: ");
            String o = sc.nextLine();
            switch (o) {
                case "1":
                    reservationService.list().forEach(System.out::println);
                    break;
                case "2":
                    System.out.print("ID de la reservación a actualizar estado: ");
                    int id = Integer.parseInt(sc.nextLine());

                    Optional<ReservationService.Reservation> opt = reservationService.findById(id);

                    if (opt.isPresent()) {
                        ReservationService.Reservation r = opt.get();

                        // Solicitar SOLO el nuevo estado
                        System.out.print("Nuevo Estado (CANCELADA/PENDIENTE/CONFIRMADA) para ID " + id + ": ");
                        String nuevoEstado = sc.nextLine().toUpperCase();

                        // Re-utilizando los datos originales y solo cambiando el estado
                        boolean up = reservationService.update(
                                id,
                                r.getClienteNombre(),
                                r.getFecha(),
                                r.getPax(),
                                nuevoEstado,
                                r.getTipoEvento()
                        );

                        System.out.println(up ? "Estado actualizado a " + nuevoEstado + "." : "Error al actualizar.");
                    } else {
                        System.out.println("Reservación no encontrada.");
                    }
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }


    // ---------- CRUD Helpers ----------

    private static void crudUsuarios() {
        while (true) {
            System.out.println("\n--- CRUD USUARIOS ---");
            System.out.println("1. Crear usuario");
            System.out.println("2. Listar usuarios");
            System.out.println("3. Actualizar usuario");
            System.out.println("4. Eliminar usuario");
            System.out.println("0. Volver");
            String o = sc.nextLine();
            switch (o) {
                case "1":
                    System.out.print("Nombre: ");
                    String n = sc.nextLine();

                    System.out.print("Contraseña: ");
                    String cont = sc.nextLine();
                    System.out.print("Correo: ");
                    String c = sc.nextLine();

                    System.out.print("Rol (ADMINISTRADOR/CLIENTE/EMPLEADO): ");
                    Role rol = Role.valueOf(sc.nextLine().toUpperCase());

                    userService.createUser(n, cont, c, rol);
                    System.out.println("Usuario creado.");
                    break;
                case "2":
                    userService.listUsers().forEach(System.out::println);
                    break;
                case "3":
                    System.out.print("ID a actualizar: ");
                    int idU = Integer.parseInt(sc.nextLine());
                    System.out.print("Nuevo Nombre: ");
                    String nn = sc.nextLine();

                    System.out.print("Nueva Contraseña: ");
                    String ncont = sc.nextLine();
                    System.out.print("Nuevo Correo: ");
                    String nc = sc.nextLine();

                    System.out.print("Nuevo Rol: ");
                    Role nrol = Role.valueOf(sc.nextLine().toUpperCase());

                    boolean updated = userService.updateUser(idU, nn, ncont, nc, nrol);
                    System.out.println(updated ? "Actualizado." : "No encontrado.");
                    break;
                case "4":
                    System.out.print("ID a eliminar: ");
                    int delId = Integer.parseInt(sc.nextLine());
                    boolean del = userService.deleteUser(delId);
                    System.out.println(del ? "Eliminado." : "No encontrado.");
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    private static void crudEventos() {
        while (true) {
            System.out.println("\n--- CRUD EVENTOS ---");
            System.out.println("1. Crear evento");
            System.out.println("2. Listar eventos");
            System.out.println("3. Actualizar evento");
            System.out.println("4. Eliminar evento");
            System.out.println("0. Volver");
            String o = sc.nextLine();
            switch (o) {
                case "1":
                    System.out.print("Nombre evento: ");
                    String nom = sc.nextLine();
                    System.out.print("Fecha: ");
                    String fecha = sc.nextLine();
                    System.out.print("Descripción: ");
                    String desc = sc.nextLine();
                    // Campo 'local'
                    System.out.print("Local (local100 o local106): ");
                    String local = sc.nextLine();

                    eventService.create(nom, fecha, desc, local);
                    System.out.println("Evento creado.");
                    break;
                case "2":
                    eventService.list().forEach(System.out::println);
                    break;
                case "3":
                    System.out.print("ID evento: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Nuevo nombre: ");
                    String n2 = sc.nextLine();
                    System.out.print("Nueva fecha: ");
                    String f2 = sc.nextLine();
                    System.out.print("Nueva descripción: ");
                    String d2 = sc.nextLine();
                    // Campo 'local'
                    System.out.print("Nuevo Local (local100 o local106): ");
                    String l2 = sc.nextLine();

                    boolean up = eventService.update(id, n2, f2, d2, l2);
                    System.out.println(up ? "Actualizado." : "No encontrado.");
                    break;
                case "4":
                    System.out.print("ID a eliminar: ");
                    int iddel = Integer.parseInt(sc.nextLine());
                    boolean del = eventService.delete(iddel);
                    System.out.println(del ? "Eliminado." : "No encontrado.");
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    // ADMINISTRADOR: Acceso completo y control de eliminación
    private static void crudReservaciones(User user) {
        boolean isAdmin = user.getRol() == com.restaurante.models.Role.ADMINISTRADOR;

        while (true) {
            System.out.println("\n--- CRUD RESERVACIONES ---");
            System.out.println("1. Crear reservación");
            System.out.println("2. Listar reservaciones");
            System.out.println("3. Actualizar reservación");

            if (isAdmin) { // Solo muestra la opción de eliminar si es Administrador
                System.out.println("4. Eliminar reservación");
            }

            System.out.println("0. Volver");
            String o = sc.nextLine();

            switch (o) {
                case "1":
                    // MODIFICACIÓN: LÓGICA DE EVENTO ESPECIAL CON LISTA
                    System.out.print("¿Tiene algún evento en especial? (SI/NO): ");
                    String tieneEvento = sc.nextLine().toUpperCase();
                    String tipoEvento = "";

                    if (tieneEvento.equals("SI")) {
                        System.out.println("\n--- EVENTOS DISPONIBLES ---");
                        // Muestra la lista de eventos creados (CORREGIDO: getTitulo() en lugar de getNombre())
                        eventService.list().forEach(e -> System.out.println(" - " + e.getTitulo()));
                        System.out.print("Ingrese el nombre del evento: ");
                        tipoEvento = sc.nextLine();
                    }

                    System.out.print("Nombre cliente: ");
                    String nom = sc.nextLine();
                    System.out.print("Fecha: ");
                    String fecha = sc.nextLine();
                    System.out.print("PAX: ");
                    int pax = Integer.parseInt(sc.nextLine());

                    reservationService.create(nom, fecha, pax, tipoEvento);
                    System.out.println("Reservación creada con estado PENDIENTE.");
                    break;
                case "2":
                    // ... (Resto del código para listar)
                    reservationService.list().forEach(System.out::println);
                    break;
                case "3":
                    // ... (Resto del código para actualizar)
                    System.out.print("ID a actualizar: ");
                    int id = Integer.parseInt(sc.nextLine());

                    System.out.print("Nuevo nombre cliente: ");
                    String n2 = sc.nextLine();
                    System.out.print("Nueva fecha: ");
                    String f2 = sc.nextLine();
                    System.out.print("Nuevo pax: ");
                    int p2 = Integer.parseInt(sc.nextLine());

                    System.out.print("Nuevo Estado (CANCELADA/PENDIENTE/CONFIRMADA): ");
                    String estado2 = sc.nextLine().toUpperCase();

                    System.out.print("Nuevo tipo de evento: ");
                    String tipoEvento2 = sc.nextLine();

                    boolean up = reservationService.update(id, n2, f2, p2, estado2, tipoEvento2);
                    System.out.println(up ? "Actualizado." : "No encontrado.");
                    break;
                case "4":
                    // ... (Resto del código para eliminar)
                    if (isAdmin) {
                        System.out.print("ID a eliminar: ");
                        int idd = Integer.parseInt(sc.nextLine());
                        boolean del = reservationService.delete(idd);
                        System.out.println(del ? "Eliminado." : "No encontrado.");
                    } else {
                        System.out.println("Opción inválida. Solo el ADMINISTRADOR puede eliminar reservaciones.");
                    }
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    // Este método debe estar dentro de la clase Main
    private static void crudPedidos() {
        while (true) {
            System.out.println("\n--- CRUD PEDIDOS ---");
            System.out.println("1. Crear pedido");
            System.out.println("2. Listar pedidos");
            System.out.println("3. Actualizar pedido");
            System.out.println("4. Eliminar pedido");
            System.out.println("0. Volver");
            String o = sc.nextLine();

            switch (o) {
                case "1":
                    // --- LÓGICA DE CREACIÓN DE PEDIDO ---
                    System.out.print("Nombre cliente para el pedido: ");
                    String cliente = sc.nextLine();

                    double precioTotal = 0.0;
                    StringBuilder descripcionPedido = new StringBuilder();
                    boolean agregarMas = true;

                    while (agregarMas) {
                        System.out.println("\n--- SELECCIÓN DE ÍTEMS DEL MENÚ ---");
                        System.out.println("1. Seleccionar Platillo");
                        System.out.println("2. Seleccionar Bebida");
                        System.out.println("3. Seleccionar Adicional");
                        System.out.println("0. Terminar Pedido y Guardar");
                        System.out.print("Elige una categoría o termina (0): ");

                        String catOpt = sc.nextLine();

                        if (catOpt.equals("0")) {
                            agregarMas = false;
                            continue;
                        }

                        List<? extends MenuService.MenuItem> items = null;
                        String categoriaNombre = "";

                        switch (catOpt) {
                            case "1":
                                items = menuService.listPlatillos();
                                categoriaNombre = "Platillo";
                                break;
                            case "2":
                                items = menuService.listBebidas();
                                categoriaNombre = "Bebida";
                                break;
                            case "3":
                                items = menuService.listAdicionales();
                                categoriaNombre = "Adicional";
                                break;
                            default:
                                System.out.println("Opción de categoría inválida.");
                                continue;
                        }

                        if (items != null && !items.isEmpty()) {
                            System.out.println("\n--- " + categoriaNombre.toUpperCase() + "S DISPONIBLES ---");
                            items.forEach(item ->
                                    System.out.println(item.getId() + ". " + item.getNombre() + " - " + MenuService.FORMATO_MONEDA.format(item.getPrecio()))
                            );

                            System.out.print("Ingrese el ID del " + categoriaNombre.toLowerCase() + " que desea agregar: ");
                            try {
                                int itemId = Integer.parseInt(sc.nextLine());

                                Optional<? extends MenuService.MenuItem> selectedItem = items.stream()
                                        .filter(item -> item.getId() == itemId)
                                        .findFirst();

                                if (selectedItem.isPresent()) {
                                    MenuService.MenuItem item = selectedItem.get();

                                    // ACUMULAR PRECIO Y DESCRIPCIÓN
                                    precioTotal += item.getPrecio();
                                    if (descripcionPedido.length() > 0) {
                                        descripcionPedido.append(", ");
                                    }
                                    descripcionPedido.append(item.getNombre());

                                    System.out.println(item.getNombre() + " agregado. Precio actual: " + MenuService.FORMATO_MONEDA.format(precioTotal));
                                } else {
                                    System.out.println("ID no encontrado en la lista de " + categoriaNombre.toLowerCase() + "s.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada inválida. Por favor, ingrese un número ID.");
                            }
                        } else if (items != null) {
                            System.out.println("No hay " + categoriaNombre.toLowerCase() + "s disponibles en el menú.");
                        }
                    }

                    if (precioTotal > 0) {
                        System.out.println("\n--- PEDIDO FINAL ---");
                        System.out.println("Descripción: " + descripcionPedido.toString());
                        System.out.println("Precio Total: " + MenuService.FORMATO_MONEDA.format(precioTotal));

                        orderService.create(cliente, descripcionPedido.toString(), precioTotal);
                        System.out.println("Pedido creado exitosamente.");
                    } else {
                        System.out.println("Pedido cancelado o sin ítems seleccionados.");
                    }
                    break;
                // --- FIN LÓGICA DE CREACIÓN DE PEDIDO ---

                case "2":
                    orderService.list().forEach(System.out::println);
                    break;

                case "3":
                    // --- INICIO LÓGICA DE ACTUALIZACIÓN INTERACTIVA ---
                    System.out.print("ID del pedido a actualizar: ");
                    int id = 0;
                    try {
                        id = Integer.parseInt(sc.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("ID inválido.");
                        continue;
                    }

                    Optional<OrderService.Pedido> opt = orderService.findById(id);

                    if (opt.isPresent()) {
                        OrderService.Pedido pedidoOriginal = opt.get();

                        // --- CORRECCIÓN: Usar métodos GETTER para acceder a los datos ---
                        String nuevoCliente = pedidoOriginal.getCliente();
                        String nuevaDescripcion = pedidoOriginal.getDescripcion();
                        double nuevoPrecio = pedidoOriginal.getPrecio();
                        // -----------------------------------------------------------------

                        boolean actualizar = true;
                        while (actualizar) {
                            System.out.println("\n--- ACTUALIZAR PEDIDO #" + id + " ---");
                            System.out.println("1. Cliente (Actual: " + nuevoCliente + ")");
                            System.out.println("2. Ítems/Productos (Actual: " + nuevaDescripcion + ")");
                            System.out.println("3. Precio (Actual: " + MenuService.FORMATO_MONEDA.format(nuevoPrecio) + ")");
                            System.out.println("4. Aplicar Cambios y Guardar");
                            System.out.println("0. Cancelar y Volver");
                            System.out.print("Elige la opción a modificar: ");
                            String actOpt = sc.nextLine();

                            switch (actOpt) {
                                case "1":
                                    System.out.print("Nuevo Cliente (Actual: " + nuevoCliente + "): ");
                                    nuevoCliente = sc.nextLine();
                                    System.out.println("Cliente actualizado temporalmente.");
                                    break;

                                case "2":
                                    // Reiniciar la lógica de selección de ítems
                                    double tempPrecio = 0.0;
                                    StringBuilder tempDescripcion = new StringBuilder();
                                    boolean agregarProductos = true;

                                    System.out.println("\n*** REINICIANDO SELECCIÓN DE PRODUCTOS ***");

                                    while (agregarProductos) {
                                        System.out.println("\n--- SELECCIÓN DE ÍTEMS DEL MENÚ ---");
                                        System.out.println("1. Platillo");
                                        System.out.println("2. Bebida");
                                        System.out.println("3. Adicional");
                                        System.out.println("0. Terminar Selección");
                                        System.out.print("Elige una categoría o termina (0): ");

                                        String itemOpt = sc.nextLine();

                                        if (itemOpt.equals("0")) {
                                            agregarProductos = false;
                                            continue;
                                        }

                                        List<? extends MenuService.MenuItem> itemsUpdate = null;
                                        String catName = "";

                                        switch (itemOpt) {
                                            case "1":
                                                itemsUpdate = menuService.listPlatillos();
                                                catName = "Platillo";
                                                break;
                                            case "2":
                                                itemsUpdate = menuService.listBebidas();
                                                catName = "Bebida";
                                                break;
                                            case "3":
                                                itemsUpdate = menuService.listAdicionales();
                                                catName = "Adicional";
                                                break;
                                            default:
                                                System.out.println("Opción de categoría inválida.");
                                                continue;
                                        }

                                        if (itemsUpdate != null && !itemsUpdate.isEmpty()) {
                                            System.out.println("\n--- " + catName.toUpperCase() + "S DISPONIBLES ---");
                                            itemsUpdate.forEach(item ->
                                                    System.out.println(item.getId() + ". " + item.getNombre() + " - " + MenuService.FORMATO_MONEDA.format(item.getPrecio()))
                                            );

                                            System.out.print("Ingrese el ID del " + catName.toLowerCase() + " que desea agregar: ");
                                            try {
                                                int itemId = Integer.parseInt(sc.nextLine());

                                                Optional<? extends MenuService.MenuItem> selectedItem = itemsUpdate.stream()
                                                        .filter(item -> item.getId() == itemId)
                                                        .findFirst();

                                                if (selectedItem.isPresent()) {
                                                    MenuService.MenuItem item = selectedItem.get();

                                                    tempPrecio += item.getPrecio();
                                                    if (tempDescripcion.length() > 0) {
                                                        tempDescripcion.append(", ");
                                                    }
                                                    tempDescripcion.append(item.getNombre());

                                                    System.out.println(item.getNombre() + " agregado. Precio actual: " + MenuService.FORMATO_MONEDA.format(tempPrecio));
                                                } else {
                                                    System.out.println("ID no encontrado.");
                                                }
                                            } catch (NumberFormatException e) {
                                                System.out.println("Entrada inválida.");
                                            }
                                        }
                                    } // Fin del bucle de selección de productos

                                    // Asignar los nuevos valores si se seleccionó algo
                                    if (tempPrecio > 0) {
                                        nuevaDescripcion = tempDescripcion.toString();
                                        nuevoPrecio = tempPrecio;
                                        System.out.println("\nÍtems y Precio actualizados temporalmente. Total temporal: " + MenuService.FORMATO_MONEDA.format(nuevoPrecio));
                                    } else {
                                        System.out.println("\nNo se seleccionaron ítems. Se mantienen los valores originales.");
                                    }
                                    break;

                                case "3":
                                    System.out.print("Nuevo Precio (Actual: " + nuevoPrecio + "): ");
                                    try {
                                        nuevoPrecio = Double.parseDouble(sc.nextLine());
                                        System.out.println("Precio actualizado temporalmente.");
                                    } catch (NumberFormatException e) {
                                        System.out.println("Formato de precio inválido. Se mantiene el valor original.");
                                    }
                                    break;

                                case "4":
                                    // Aplicar y guardar los cambios
                                    boolean up = orderService.update(id, nuevoCliente, nuevaDescripcion, nuevoPrecio);
                                    System.out.println(up ? "Pedido actualizado correctamente." : "Error al guardar la actualización.");
                                    actualizar = false; // Salir del bucle de actualización
                                    break;

                                case "0":
                                    System.out.println("Actualización cancelada.");
                                    actualizar = false;
                                    break;

                                default:
                                    System.out.println("Opción inválida.");
                            }
                        }

                    } else {
                        System.out.println("Pedido con ID " + id + " no encontrado.");
                    }
                    // --- FIN LÓGICA DE ACTUALIZACIÓN INTERACTIVA ---
                    break;

                case "4":
                    System.out.print("ID a eliminar: ");
                    int idd = Integer.parseInt(sc.nextLine());
                    boolean del = orderService.delete(idd);
                    System.out.println(del ? "Eliminado." : "No encontrado.");
                    break;

                case "0":
                    return;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }


}