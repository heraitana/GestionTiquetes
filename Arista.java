/**
 * Representa una conexión ponderada hacia un vértice vecino en el grafo.
 */
public class Arista {

    // Atributos
    private final String destino;
    private final int peso;

    // Constructor
    public Arista(String destino, int peso) {
        this.destino = destino;
        this.peso = peso;
    }

    // Getters
    public String getDestino() {
        return destino;
    }

    public int getPeso() {
        return peso;
    }
}