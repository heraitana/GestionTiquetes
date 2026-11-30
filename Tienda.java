public class Tienda {

    private final ArbolProductos inventario;
    private final ColaClientes colaClientes;

    public Tienda() {
        inventario = new ArbolProductos();
        colaClientes = new ColaClientes();
    }

    public ArbolProductos getInventario() {
        return inventario;
    }

    public ColaClientes getColaClientes() {
        return colaClientes;
    }

    public boolean agregarProducto(Producto producto) {
        return inventario.insertar(producto);
    }

    public Producto buscarProducto(String nombre) {
        return inventario.buscar(nombre);
    }

    public boolean agregarCliente(Cliente cliente) {
        if (cliente == null) return false;
        colaClientes.insertarCliente(cliente);
        return true;
    }

    public boolean agregarAlCarrito(Cliente cliente, String nombreProducto, int cantidad) {
        if (cliente == null || nombreProducto == null || cantidad <= 0) {
            return false;
        }

        Producto productoInventario = inventario.buscar(nombreProducto);

        if (productoInventario == null || productoInventario.getCantidad() < cantidad) {
            return false;
        }

        Producto productoCarrito = new Producto(
                productoInventario.getNombre(),
                productoInventario.getPrecio(),
                productoInventario.getCategoria(),
                productoInventario.getFechaVencimiento(),
                cantidad
        );

        // Conserva las imágenes asociadas al producto.
        for (String imagen : productoInventario.getListaImagenes()) {
            productoCarrito.agregarImagen(imagen);
        }

        cliente.getCarro().agregarProducto(productoCarrito);

        // Descuenta del stock disponible.
        productoInventario.setCantidad(productoInventario.getCantidad() - cantidad);

        return true;
    }

    public Cliente procesarSiguienteCliente() {
        Cliente cliente = colaClientes.atenderCliente();

        if (cliente == null) {
            System.out.println("No hay clientes pendientes.");
            return null;
        }

        System.out.println(generarFactura(cliente));
        return cliente;
    }

    public String generarFactura(Cliente cliente) {
        if (cliente == null) {
            return "No se puede generar una factura sin cliente.";
        }

        StringBuilder factura = new StringBuilder();
        factura.append("\n========== FACTURA ==========\n");
        factura.append("Cliente: ").append(cliente.getNombre()).append("\n");
        factura.append("Identificación: ").append(cliente.getIdentificacion()).append("\n");
        factura.append("Tipo: ").append(cliente.getPrioridadTexto()).append("\n");
        factura.append("------------------------------\n");

        if (cliente.getCarro().getTamano() == 0) {
            factura.append("El carrito está vacío.\n");
            factura.append("------------------------------\n");
            factura.append("TOTAL: ₡0.00\n");
            factura.append("==============================");
            return factura.toString();
        }

        // Recorremos la representación textual de la lista de forma controlada.
        // Para obtener el total usamos el reporte de costos de la lista.
        String reporte = cliente.getCarro().obtenerReporteCostos();
        factura.append(reporte).append("\n");
        factura.append("------------------------------\n");

        double total = calcularTotalCarrito(cliente);
        factura.append(String.format("TOTAL: ₡%.2f%n", total));
        factura.append("==============================");

        return factura.toString();
    }

    public double calcularTotalCarrito(Cliente cliente) {
        if (cliente == null) return 0;

        double total = 0;
        return cliente.getCarro().obtenerTotal();
    }

    public String obtenerInventario() {
        return inventario.obtenerInventario();
    }
}

