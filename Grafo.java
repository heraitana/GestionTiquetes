import java.util.*;

public class Grafo {


    // Atributos
    private final Map<String, List<Arista>> listaAdyacencia;

    // Métodos
    // Constructor
    public Grafo() {
        listaAdyacencia = new HashMap<>();
    }

    public void agregarVertice(String nuevaVertice) {
        listaAdyacencia.putIfAbsent(nuevaVertice, new ArrayList<>());
    }

    // Agrega una arista no dirigida entre dos ubicaciones.
    // Devuelve true si se agregó, o false si los datos no son válidos.
    public boolean agregarArista(String origen, String nuevoDestino, int pesoArista) {
        // 1. El peso debe ser positivo
        if (pesoArista <= 0) {
            return false;
        }
        // 2. No se permite una arista de un vértice hacia sí mismo
        if (origen.equals(nuevoDestino)) {
            return false;
        }
        // 3. No se permiten aristas repetidas
        if (existeArista(origen, nuevoDestino)) {
            return false;
        }

        agregarVertice(origen); // El algoritmo se asegura de agregar los vértices si son nuevos
        agregarVertice(nuevoDestino);
        // El algoritmo agrega la arista a ambos vértices involucrados
        listaAdyacencia.get(origen).add(new Arista(nuevoDestino, pesoArista));
        listaAdyacencia.get(nuevoDestino).add(new Arista(origen, pesoArista));
        return true;
    }

    public boolean existeVertice(String nombre) {
        return listaAdyacencia.containsKey(nombre);//containsKey es el método del Map que dice si una llave está en él
    }

    // Indica si ya existe una arista entre dos vértices.
    public boolean existeArista(String origen, String destino) {
        for (Arista arista : obtenerVecinos(origen)) {
            if (arista.destino().equals(destino)) {
                return true;
            }
        }
        return false;
    }

    // Devuelve la lista de aristas (vecinos y pesos) de un vértice.
    // Si el vértice no existe, devuelve una lista vacía.
    public List<Arista> obtenerVecinos(String nombre) {
        return listaAdyacencia.getOrDefault(nombre, new ArrayList<>());
    }

    public boolean estaConectado(String inicio, String destino) {
        if (!existeVertice(inicio) || !existeVertice(destino)) {
            return false;
        }

        Set<String> visitados = new HashSet<>();
        Queue<String> cola = new LinkedList<>();

        cola.add(inicio);
        visitados.add(inicio);

        while (!cola.isEmpty()) {
            String actual = cola.poll();

            if (actual.equals(destino)) {
                return true;
            }

            for (Arista arista : listaAdyacencia.get(actual)) {
                String vecino = arista.destino();
                if (visitados.add(vecino)) {   // add devuelve false si ya estaba
                    cola.add(vecino);
                }
            }
        }

        return false;
    }

    public void mostrarGrafo() {
        for (Map.Entry<String, List<Arista>> entry : listaAdyacencia.entrySet()) {
            System.out.print(entry.getKey() + " -> ");
            for (Arista arista : entry.getValue()) {
                System.out.print("(" + arista.destino() + "," + arista.peso() + ") ");
            }
            System.out.println();
        }
    }

    /**
     public void algoritmoDijkstra(String inicio,
     Map<String, Integer> distancias,
     Map<String, String> predecesores) {
     // Se inicializa una cola de prioridad (funcionalidad min-heap) para explorar los vértices
     PriorityQueue<Vertice> colaVertices = new PriorityQueue<>(Comparator.comparingInt(Vertice::getDistancia));

     // Inicialización
     for (String vertice : listaAdyacencia.keySet()) {
     distancias.put(vertice, Integer.MAX_VALUE);  // Inicialmente, todas las distancias son infinitas por defecto
     predecesores.put(vertice, null);
     }

     distancias.put(inicio, 0);  // La distancia al vértice de inicio es 0 por defecto
     colaVertices.add(new Vertice(inicio, 0));

     while (!colaVertices.isEmpty()) {
     Vertice v = colaVertices.poll();
     String verticeActual = v.getNombre();

     // Explorar todos los vecinos
     for (Arista arista : listaAdyacencia.get(verticeActual)) {
     String vecino = arista.getDestino();
     int nuevaDistancia = distancias.get(verticeActual) + arista.getPeso();

     if (nuevaDistancia < distancias.get(vecino)) {
     distancias.put(vecino, nuevaDistancia);
     predecesores.put(vecino, verticeActual);
     colaVertices.add(new Vertice(vecino, nuevaDistancia));
     }
     }
     }
     }
     **/
    public List<String> reconstruirCamino(String inicio, String destino, Map<String, String> predecesores) {
        List<String> camino = new ArrayList<>();

        for (String verticeActual = destino; verticeActual != null; verticeActual = predecesores.get(verticeActual)) {
            camino.add(verticeActual);
        }

        Collections.reverse(camino);
        if (camino.getFirst().equals(inicio)) {
            return camino;
        }

        return new ArrayList<>();
    }
}
