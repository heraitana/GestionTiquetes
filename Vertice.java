/**
 * Clase auxiliar utilizada en la cola de prioridad de Dijkstra para ordenar
 * los vértices según su distancia acumulada más corta.
 */
public class Vertice {

    // Atributos
    private final String nombre;
    private final int distancia;

    // Constructor
    public Vertice(String nombre, int distancia) {
        this.nombre = nombre;
        this.distancia = distancia;
    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public int getDistancia() {
        return distancia;
    }
}