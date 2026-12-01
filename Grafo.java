import java.util.*;

/**
 * Representa un grafo ponderado y no dirigido mediante una lista de adyacencia.
 * Almacena ubicaciones como vértices y distancias en kilómetros como pesos de las aristas.
 */
public class Grafo {

    // Atributos
    private final Map<String, List<Arista>> listaAdyacencia;

    // Constructor
    public Grafo() {
        listaAdyacencia = new HashMap<>();
    }

    /**
     * Inserta un nuevo vértice (ubicación) en el grafo si aún no existe.
     */
    public void insertarVertice(String nuevaVertice) {
        if (nuevaVertice != null && !nuevaVertice.isBlank()) {
            listaAdyacencia.putIfAbsent(nuevaVertice.trim(), new ArrayList<>());
        }
    }

    /**
     * Inserta una arista no dirigida entre dos ubicaciones con el mismo peso en ambos sentidos.
     * Devuelve true si se agregó, o false si los datos no son válidos o la arista ya existe.
     */
    public boolean insertarArista(String origen, String nuevoDestino, int pesoArista) {
        // 1. Validación de nulos y peso positivo (el peso debe ser positivo)
        if (origen == null || nuevoDestino == null || pesoArista <= 0) {
            return false;
        }
        origen = origen.trim();
        nuevoDestino = nuevoDestino.trim();

        // 2. No se permite una arista de un vértice hacia sí mismo
        if (origen.equals(nuevoDestino)) {
            return false;
        }
        // 3. No se permiten aristas repetidas
        if (existeArista(origen, nuevoDestino)) {
            return false;
        }

        insertarVertice(origen); // El algoritmo se asegura de agregar los vértices si son nuevos
        insertarVertice(nuevoDestino);
        // El algoritmo agrega la arista a ambos vértices involucrados
        listaAdyacencia.get(origen).add(new Arista(nuevoDestino, pesoArista));
        listaAdyacencia.get(nuevoDestino).add(new Arista(origen, pesoArista));
        return true;
    }

    /**
     * Verifica si una ubicación existe como vértice en el grafo.
     */
    public boolean existeVertice(String nombre) {
        if (nombre == null) return false;
        return listaAdyacencia.containsKey(nombre.trim());
    }

    /**
     * Indica si ya existe una arista directa entre dos vértices.
     */
    public boolean existeArista(String origen, String destino) {
        if (origen == null || destino == null) return false;
        for (Arista arista : obtenerVecinos(origen.trim())) {
            if (arista.getDestino().equals(destino.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Devuelve la lista de aristas (vecinos y pesos) de un vértice.
     * Si el vértice no existe, devuelve una lista vacía.
     */
    public List<Arista> obtenerVecinos(String nombre) {
        if (nombre == null) return new ArrayList<>();
        return listaAdyacencia.getOrDefault(nombre.trim(), new ArrayList<>());
    }

    /**
     * Verifica si un vértice existe en el grafo y tiene al menos una conexión
     * (no está aislado del resto de la estructura).
     */
    public boolean estaConectado(String ubicacion) {
        if (!existeVertice(ubicacion)) {
            return false;
        }
        return !obtenerVecinos(ubicacion).isEmpty();
    }

    /**
     * Verifica mediante búsqueda en anchura (BFS) si existe un camino entre dos ubicaciones.
     */
    public boolean estaConectado(String inicio, String destino) {
        if (!existeVertice(inicio) || !existeVertice(destino)) {
            return false;
        }
        inicio = inicio.trim();
        destino = destino.trim();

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
                String vecino = arista.getDestino();
                if (visitados.add(vecino)) {   // add devuelve false si ya estaba
                    cola.add(vecino);
                }
            }
        }

        return false;
    }

    /**
     * Muestra en consola todas las ubicaciones y sus conexiones directas con pesos.
     */
    public void mostrarGrafo() {
        for (Map.Entry<String, List<Arista>> entry : listaAdyacencia.entrySet()) {
            System.out.print(entry.getKey() + " -> ");
            for (Arista arista : entry.getValue()) {
                System.out.print("(" + arista.getDestino() + ", " + arista.getPeso() + " km) ");
            }
            System.out.println();
        }
    }

    /**
     * Calcula el camino más corto y la distancia total entre origen y destino usando Dijkstra.
     * Si alguno de los vértices no existe o no hay ruta entre ellos, devuelve un resultado vacío
     * con distancia -1.
     */
    public ResultadoDijkstra dijkstra(String origen, String destino) {
        if (!existeVertice(origen) || !existeVertice(destino)) {
            return new ResultadoDijkstra(new ArrayList<>(), -1);
        }
        origen = origen.trim();
        destino = destino.trim();

        Map<String, Integer> distancias = new HashMap<>();
        Map<String, String> predecesores = new HashMap<>();

        algoritmoDijkstra(origen, distancias, predecesores);

        int distanciaFinal = distancias.getOrDefault(destino, Integer.MAX_VALUE);
        if (distanciaFinal == Integer.MAX_VALUE) {
            return new ResultadoDijkstra(new ArrayList<>(), -1);
        }

        List<String> camino = reconstruirCamino(origen, destino, predecesores);
        if (camino.isEmpty()) {
            return new ResultadoDijkstra(new ArrayList<>(), -1);
        }

        return new ResultadoDijkstra(camino, distanciaFinal);
    }

    /**
     * Ejecuta el algoritmo de Dijkstra desde un vértice de inicio, llenando los mapas
     * de distancias mínimas y predecesores.
     */
    public void algoritmoDijkstra(String inicio,
                                  Map<String, Integer> distancias,
                                  Map<String, String> predecesores) {
        // Validar si hay un inicio que no existe
        if (!existeVertice(inicio)) return;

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

            if (v.getDistancia() > distancias.get(verticeActual)) {
                continue;
            }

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

    /**
     * Reconstruye la lista ordenada de vértices desde inicio hasta destino usando el mapa de predecesores.
     */
    public List<String> reconstruirCamino(String inicio, String destino, Map<String, String> predecesores) {
        List<String> camino = new ArrayList<>();

        for (String verticeActual = destino; verticeActual != null; verticeActual = predecesores.get(verticeActual)) {
            camino.add(verticeActual);
        }

        Collections.reverse(camino);
        if (camino.isEmpty()) return camino;
        if (camino.getFirst().equals(inicio)) {
            return camino;
        }

        return new ArrayList<>();
    }

    // Método main para pruebas de Persona 1 y Persona 2
    public static void main(String[] args) {
        Grafo mapaCostaRica = new Grafo();

        // Carga inicial del mapa de Costa Rica
        mapaCostaRica.insertarArista("San José", "Heredia", 11);
        mapaCostaRica.insertarArista("San José", "Alajuela", 19);
        mapaCostaRica.insertarArista("San José", "Cartago", 24);
        mapaCostaRica.insertarArista("San José", "Puntarenas", 97);
        mapaCostaRica.insertarArista("Heredia", "Limón", 147);
        mapaCostaRica.insertarArista("Alajuela", "Guanacaste", 186);

        System.out.println("=== MAPA DE PROVINCIAS (LISTA DE ADYACENCIA) ===");
        mapaCostaRica.mostrarGrafo();

        // Prueba 1: Ruta de la Tienda (San José) a Limón (debe pasar por Heredia: 11 + 147 = 158)
        System.out.println("\n=== PRUEBA 1: SAN JOSÉ -> LIMÓN ===");
        ResultadoDijkstra rutaLimon = mapaCostaRica.dijkstra("San José", "Limón");
        System.out.println(rutaLimon);

        // Prueba 2: Ruta de la Tienda (San José) a Guanacaste (debe pasar por Alajuela: 19 + 186 = 205)
        System.out.println("\n=== PRUEBA 2: SAN JOSÉ -> GUANACASTE ===");
        ResultadoDijkstra rutaGuanacaste = mapaCostaRica.dijkstra("San José", "Guanacaste");
        System.out.println(rutaGuanacaste);

        // Prueba 3: Cliente nuevo en una ubicación sin aristas (desconectada)
        System.out.println("\n=== PRUEBA 3: CLIENTE EN UBICACIÓN DESCONECTADA ===");
        mapaCostaRica.insertarVertice("Pérez Zeledón");
        System.out.println("¿Pérez Zeledón tiene conexiones?: " + mapaCostaRica.estaConectado("Pérez Zeledón"));
        System.out.println("¿Está conectado con San José?: " + mapaCostaRica.estaConectado("San José", "Pérez Zeledón"));
        ResultadoDijkstra rutaDesconectada = mapaCostaRica.dijkstra("San José", "Pérez Zeledón");
        System.out.println(rutaDesconectada);
    }
}