/*package proyecto_algoritmos;*/

import java.util.Scanner;

/**
 * Sistema básico de inventario y ventas.
 * Permite ingresar productos, registrar ventas (actualizando stock),
 * y consultar el inventario y el reporte de ventas.
 *
 * @author Davys Torres, Michael Hernandez
 * @version 1.1
 */
public class Main {

    /** Capacidad máxima de productos en el inventario */
    static final int MAX_PRODUCTOS = 100;
    /** Capacidad máxima de ventas registradas */
    static final int MAX_VENTAS = 100;

    /** Arreglo que almacena los productos */
    static Producto[] inventario = new Producto[MAX_PRODUCTOS];
    /** Arreglo que almacena las ventas realizadas */
    static Venta[] ventas = new Venta[MAX_VENTAS];

    /** Índice del siguiente espacio libre en inventario */
    static int indiceProductos = 0;
    /** Índice del siguiente espacio libre en ventas */
    static int indiceVentas = 0;

    /**
     * Método principal. Inicia el programa y muestra el menú.
     * @param args Argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        menuPrincipal(sc);
        sc.close();
    }

    // -------------------------------------------------------------------------
    // Clase Producto
    // -------------------------------------------------------------------------

    /**
     * Representa un producto del inventario con su nombre,
     * cantidad disponible y precio unitario.
     */
    public static class Producto {
        /** Nombre descriptivo del producto */
        String nombre;
        /** Cantidad disponible en inventario */
        int cantidad;
        /** Precio unitario del producto */
        double precio;

        /**
         * Constructor de un producto.
         * @param nombre   Nombre del producto.
         * @param cantidad Cantidad inicial en stock.
         * @param precio   Precio unitario.
         */
        public Producto(String nombre, int cantidad, double precio) {
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.precio = precio;
        }
    }

    // -------------------------------------------------------------------------
    // Clase Venta
    // -------------------------------------------------------------------------

    /**
     * Representa una venta realizada. Contiene el producto vendido,
     * la cantidad, el precio al que se vendió y el total calculado.
     */
    public static class Venta {
        /** Nombre del producto vendido */
        String nombreProducto;
        /** Cantidad de unidades vendidas */
        int cantidadVendida;
        /** Precio unitario en el momento de la venta */
        double precioVenta;
        /** Total a pagar (cantidad * precio) */
        double totalVenta;

        /**
         * Constructor de una venta. Calcula automáticamente el total.
         * @param nombreProducto Nombre del producto.
         * @param cantidadVendida Unidades vendidas.
         * @param precioVenta     Precio unitario aplicado.
         */
        public Venta(String nombreProducto, int cantidadVendida, double precioVenta) {
            this.nombreProducto = nombreProducto;
            this.cantidadVendida = cantidadVendida;
            this.precioVenta = precioVenta;
            this.totalVenta = cantidadVendida * precioVenta;
        }
    }

    // -------------------------------------------------------------------------
    // Menú principal
    // -------------------------------------------------------------------------

    /**
     * Despliega el menú de opciones y ejecuta la funcionalidad seleccionada.
     * Se repite hasta que el usuario elige salir.
     * @param sc Objeto Scanner para lectura de datos.
     */
    public static void menuPrincipal(Scanner sc) {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n===== SISTEMA DE INVENTARIO Y VENTAS =====");
            System.out.println("1. Ingresar producto");
            System.out.println("2. Registrar venta");
            System.out.println("3. Ver inventario");
            System.out.println("4. Ver reporte de ventas");
            System.out.println("5. Salir");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero(sc);
            sc.nextLine(); // Limpiar el salto de línea pendiente

            switch (opcion) {
                case 1:
                    ingresarProducto(sc);
                    break;
                case 2:
                    registrarVenta(sc);
                    break;
                case 3:
                    mostrarInventario();
                    break;
                case 4:
                    mostrarReporteVentas();
                    break;
                case 5:
                    salir = true;
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Funcionalidad: Ingresar producto
    // -------------------------------------------------------------------------

    /**
     * Permite al usuario registrar un nuevo producto en el inventario.
     * Valida que el nombre no esté repetido, que la cantidad no sea negativa
     * y que el precio sea mayor a cero.
     * @param sc Objeto Scanner para leer los datos.
     */
    public static void ingresarProducto(Scanner sc) {
        if (indiceProductos >= MAX_PRODUCTOS) {
            System.out.println("No hay espacio para más productos.");
            return;
        }

        System.out.print("Nombre del producto: ");
        String nombre = sc.nextLine().trim();

        // Validar que el nombre no esté vacío
        if (nombre.isEmpty()) {
            System.out.println("El nombre no puede estar vacío.");
            return;
        }

        // Verificar si el producto ya existe
        if (buscarProducto(nombre) != null) {
            System.out.println("Ese producto ya existe. No se puede duplicar.");
            return;
        }

        int cantidad = leerEnteroPositivo(sc, "Cantidad: ");
        double precio = leerDoublePositivo(sc, "Precio: ");

        inventario[indiceProductos] = new Producto(nombre, cantidad, precio);
        indiceProductos++;

        System.out.println("Producto registrado correctamente.");
    }

    // -------------------------------------------------------------------------
    // Funcionalidad: Registrar venta
    // -------------------------------------------------------------------------

    /**
     * Permite registrar una venta. Busca el producto, verifica el stock,
     * descuenta la cantidad vendida, crea una venta y la almacena.
     * @param sc Objeto Scanner para entrada de datos.
     */
    public static void registrarVenta(Scanner sc) {
        if (indiceVentas >= MAX_VENTAS) {
            System.out.println("Se ha alcanzado el límite de ventas registradas.");
            return;
        }

        System.out.print("Nombre del producto a vender: ");
        String nombre = sc.nextLine().trim();

        Producto producto = buscarProducto(nombre);
        if (producto == null) {
            System.out.println("Producto no encontrado.");
            return;
        }

        int cantidadVender = leerEnteroPositivo(sc, "Cantidad a vender: ");

        if (cantidadVender <= 0) {
            System.out.println("La cantidad debe ser mayor a cero.");
            return;
        }

        if (cantidadVender > producto.cantidad) {
            System.out.println("No hay stock suficiente. Stock actual: " + producto.cantidad);
            return;
        }

        // Actualizar stock
        producto.cantidad -= cantidadVender;

        // Registrar la venta
        Venta nuevaVenta = new Venta(producto.nombre, cantidadVender, producto.precio);
        ventas[indiceVentas] = nuevaVenta;
        indiceVentas++;

        System.out.println("Venta registrada correctamente.");
        System.out.println("Total a pagar: $" + nuevaVenta.totalVenta);
    }

    // -------------------------------------------------------------------------
    // Métodos de búsqueda y cálculo
    // -------------------------------------------------------------------------

    /**
     * Busca un producto en el inventario por su nombre.
     * La comparación no distingue mayúsculas/minúsculas.
     * @param nombre Nombre del producto a buscar.
     * @return El objeto Producto si se encuentra; null en caso contrario.
     */
    public static Producto buscarProducto(String nombre) {
        for (int i = 0; i < indiceProductos; i++) {
            if (inventario[i].nombre.equalsIgnoreCase(nombre)) {
                return inventario[i];
            }
        }
        return null;
    }

    /**
     * Calcula la suma total de todas las ventas registradas.
     * @return Total general vendido.
     */
    public static double calcularTotalVentas() {
        double total = 0;
        for (int i = 0; i < indiceVentas; i++) {
            total += ventas[i].totalVenta;
        }
        return total;
    }

    // -------------------------------------------------------------------------
    // Reportes
    // -------------------------------------------------------------------------

    /**
     * Muestra por consola el inventario actual.
     * Indica un aviso de "STOCK BAJO" cuando la cantidad es 5 o menor.
     */
    public static void mostrarInventario() {
        System.out.println("\n===== INVENTARIO =====");
        if (indiceProductos == 0) {
            System.out.println("No hay productos registrados.");
            return;
        }

        for (int i = 0; i < indiceProductos; i++) {
            Producto p = inventario[i];
            System.out.println("Producto: " + p.nombre);
            System.out.println("Cantidad: " + p.cantidad);
            System.out.println("Precio: $" + p.precio);
            if (p.cantidad <= 5) {
                System.out.println("Estado: STOCK BAJO");
            }
            System.out.println("--------------------------");
        }
    }

    /**
     * Muestra por consola el reporte de todas las ventas realizadas,
     * incluyendo el total por venta y el total general recaudado.
     */
    public static void mostrarReporteVentas() {
        System.out.println("\n===== REPORTE DE VENTAS =====");
        if (indiceVentas == 0) {
            System.out.println("No hay ventas registradas.");
            return;
        }

        for (int i = 0; i < indiceVentas; i++) {
            Venta v = ventas[i];
            System.out.println("Producto: " + v.nombreProducto);
            System.out.println("Cantidad vendida: " + v.cantidadVendida);
            System.out.println("Precio unitario: $" + v.precioVenta);
            System.out.println("Total venta: $" + v.totalVenta);
            System.out.println("--------------------------");
        }

        double totalGeneral = calcularTotalVentas();
        System.out.println("TOTAL GENERAL VENDIDO: $" + totalGeneral);
    }

    // -------------------------------------------------------------------------
    // Métodos auxiliares de entrada robusta
    // -------------------------------------------------------------------------

    /**
     * Lee un número entero desde el teclado. Repite la solicitud si el usuario
     * ingresa un valor no entero.
     * @param sc Scanner de entrada.
     * @return Número entero leído.
     */
    public static int leerEntero(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Entrada inválida. Ingrese un número entero: ");
            sc.next(); // descartar entrada incorrecta
        }
        return sc.nextInt();
    }

    /**
     * Lee un número entero positivo (incluye el cero) con un mensaje personalizado.
     * Repite hasta que se ingrese un valor válido.
     * @param sc      Scanner de entrada.
     * @param mensaje Mensaje que se muestra antes de leer.
     * @return Entero mayor o igual a cero.
     */
    public static int leerEnteroPositivo(Scanner sc, String mensaje) {
        int numero;
        while (true) {
            System.out.print(mensaje);
            if (sc.hasNextInt()) {
                numero = sc.nextInt();
                sc.nextLine(); // limpiar buffer
                if (numero > 0) break;
                else System.out.println("El valor debe ser un número positivo o cero.");
            } else {
                System.out.println("Entrada no válida. Ingrese un número entero.");
                sc.next(); // descartar entrada errónea
            }
        }
        return numero;
    }

    /**
     * Lee un número real positivo (mayor que cero) con un mensaje personalizado.
     * Repite hasta que se ingrese un valor válido.
     * @param sc      Scanner de entrada.
     * @param mensaje Mensaje que se muestra antes de leer.
     * @return Número double mayor que cero.
     */
    public static double leerDoublePositivo(Scanner sc, String mensaje) {
        double numero;
        while (true) {
            System.out.print(mensaje);
            if (sc.hasNextDouble()) {
                numero = sc.nextDouble();
                sc.nextLine(); // limpiar buffer
                if (numero > 0) break;
                else System.out.println("El valor debe ser mayor a cero.");
            } else {
                System.out.println("Entrada no válida. Ingrese un número decimal.");
                sc.next();
            }
        }
        return numero;
    }
}