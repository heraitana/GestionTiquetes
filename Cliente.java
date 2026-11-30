public class Cliente {

    private String nombre;
    private String identificacion;
    private int prioridad;
    private final ListaProductos carro;

    public Cliente(String nombre, String identificacion, int prioridad) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.setPrioridad(prioridad);
        this.carro = new ListaProductos();
    }

    public String getNombre() { return nombre; }
    public String getIdentificacion() { return identificacion; }
    public int getPrioridad() { return prioridad; }
    public ListaProductos getCarro() { return carro; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }

    public void setPrioridad(int prioridad) {
        if (prioridad >= 1 && prioridad <= 3) {
            this.prioridad = prioridad;
        } else {
            this.prioridad = 1;
        }
    }

    public String getPrioridadTexto() {
        return switch (prioridad) {
            case 2 -> "Afiliado";
            case 3 -> "Premium";
            default -> "Básico";
        };
    }

    @Override
    public String toString() {
        return "\nCliente: " + nombre +
                "\nID: " + identificacion +
                "\nPrioridad: " + getPrioridadTexto() +
                "\nArtículos en carrito: " + carro.getTamano();
    }
}

