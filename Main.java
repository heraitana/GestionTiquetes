import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Clase principal de la aplicación de gestión de inventarios.
 * Contiene el menú de consola y la rutina main() que lo invoca.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Tienda tienda = new Tienda();

    // ===== RUTINA PRINCIPAL =====

    static void main(String[] args) {
        menu();
        scanner.close();
    }

    // ===== MENÚ =====

    /** Muestra el menú en bucle hasta que el usuario elija salir. */
    public static void menu() {
        int opcion;
        do {
            System.out.println("\n===== GESTIÓN DE INVENTARIOS =====");
            System.out.println("1. Insertar producto al inventario");
            System.out.println("2. Insertar cliente en la cola");
            System.out.println("3. Atender siguiente cliente");
            System.out.println("4. Salir");
            opcion = leerEntero("Seleccione una opción: ", 1, 4);

            switch (opcion) {
                case 1 -> insertarProducto();
                case 2 -> insertarCliente();
                case 3 -> tienda.procesarSiguienteCliente();
                case 4 -> System.out.println("Saliendo del sistema. ¡Hasta pronto!");
            }
        } while (opcion != 4);
    }

    // ===== OPCIÓN 1: PRODUCTOS =====

    private static void insertarProducto() {
        System.out.println("\n--- Nuevo producto ---");
        String nombre = leerTexto("Nombre: ");
        double precio = leerDouble("Precio: ");
        String categoria = leerTexto("Categoría: ");
        String vencimiento = leerFecha("Fecha de vencimiento (AAAA-MM-DD): ");
        int cantidad = leerEntero("Cantidad: ", 1, Integer.MAX_VALUE);

        Producto producto = new Producto(nombre, precio, categoria, vencimiento, cantidad);
        if (tienda.agregarProducto(producto)) {
            System.out.println("Producto agregado al inventario.");
        } else {
            System.out.println("Ya existe un producto con ese nombre.");
        }
    }

    // ===== OPCIÓN 2: CLIENTES =====

    private static void insertarCliente() {
        if (tienda.getInventario().obtenerProductos().isEmpty()) {
            System.out.println("\nEl inventario está vacío. Agregue productos primero.");
            return;
        }

        System.out.println("\n--- Nuevo cliente ---");
        String nombre = leerTexto("Nombre: ");
        String id = leerTexto("Identificación: ");
        System.out.println("Prioridad: 1 = Básico, 2 = Afiliado, 3 = Premium");
        int prioridad = leerEntero("Prioridad: ", 1, 3);

        Cliente cliente = new Cliente(nombre, id, prioridad);
        llenarCarrito(cliente);

        tienda.agregarCliente(cliente);
        System.out.println("Cliente agregado a la cola.");
    }

    /** Llena el carrito del cliente con productos disponibles en el inventario. */
    private static void llenarCarrito(Cliente cliente) {
        System.out.println("\nInventario disponible:");
        tienda.getInventario().mostrarInventario();

        while (true) {
            System.out.print("Producto a agregar (ENTER para terminar): ");
            String nombreProducto = scanner.nextLine().trim();
            if (nombreProducto.isEmpty()) {
                break;
            }
            int cantidad = leerEntero("Cantidad: ", 1, Integer.MAX_VALUE);

            if (tienda.agregarAlCarrito(cliente, nombreProducto, cantidad)) {
                System.out.println("Agregado al carrito.");
            } else {
                System.out.println("Producto inexistente o stock insuficiente.");
            }
        }
    }

    // ===== LECTURA DE DATOS VALIDADA =====

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El valor no puede estar vacío.");
        }
    }

    private static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            System.out.print(mensaje);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // Se muestra el mensaje de error abajo.
            }
            System.out.println("Ingrese un número entero válido"
                    + (max == Integer.MAX_VALUE ? " (mayor o igual a " + min + ")." : " entre " + min + " y " + max + "."));
        }
    }

    private static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim());
                if (valor > 0) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // Se muestra el mensaje de error abajo.
            }
            System.out.println("Ingrese un número mayor que 0.");
        }
    }

    private static String leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            try {
                LocalDate.parse(texto);
                return texto;
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Use AAAA-MM-DD.");
            }
        }
    }
}
