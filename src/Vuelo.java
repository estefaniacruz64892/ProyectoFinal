import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;


public class Vuelo {

    private String codigoVuelo;
    private String origen;
    private String destino;
    private int capacidadMaxima;

    // Lista de pasajeros con reserva confirmada
    private List<Pasajero> listaPasajeros;

    // Cola de espera
    private Queue<Pasajero> listaEspera;

    // Constructor
    public Vuelo(String codigoVuelo, String origen, String destino, int capacidadMaxima) {
        this.codigoVuelo     = codigoVuelo;
        this.origen          = origen;
        this.destino         = destino;
        this.capacidadMaxima = capacidadMaxima;
        this.listaPasajeros  = new ArrayList<>();
        this.listaEspera     = new LinkedList<>();
    }

    // Getters
    public String getCodigoVuelo()         { return codigoVuelo; }
    public String getOrigen()              { return origen; }
    public String getDestino()             { return destino; }
    public int getCapacidadMaxima()        { return capacidadMaxima; }
    public List<Pasajero> getListaPasajeros() { return listaPasajeros; }
    public Queue<Pasajero> getListaEspera()   { return listaEspera; }

    //Retorna true si el vuelo ya alcanzó su capacidad máxima.
    public boolean estaLleno() {
        return listaPasajeros.size() >= capacidadMaxima;
    }

    //Agrega un pasajero a la lista confirmada.
    public void agregarPasajeroConfirmado(Pasajero p) {
        listaPasajeros.add(p);
    }

    //Elimina un pasajero de la lista confirmada por documento. Retorna true si lo encontró.
    public boolean eliminarPasajero(String documento) {
        return listaPasajeros.removeIf(p -> p.getDocumento().equals(documento));
    }

    // Agrega un pasajero a la cola de espera.
    public void agregarAEspera(Pasajero p) {
        listaEspera.add(p);
    }

    // Saca al primer pasajero de la cola de espera (dequeue) y lo mueve
    // a la lista confirmada. Retorna el pasajero promovido, o null si la cola estaba vacía.

    public Pasajero procesarSiguienteEnEspera() {
        if (!listaEspera.isEmpty()) {
            Pasajero siguiente = listaEspera.poll(); // dequeue: saca el primero de la cola
            listaPasajeros.add(siguiente);
            return siguiente;
        }
        return null;
    }

    // Busca un pasajero en la lista confirmada por documento
    public Pasajero buscarPasajeroEnVuelo(String documento) {
        for (Pasajero p : listaPasajeros) {
            if (p.getDocumento().equals(documento)) return p;
        }
        return null;
    }


    // Cuenta de forma recursiva cuántos pasajeros confirmados tiene este vuelo.

    public int contarPasajerosRecursivo(int indice) {
        // Caso base: llegamos al final de la lista
        if (indice >= listaPasajeros.size()) {
            return 0;
        }
        // Caso recursivo: 1 (este pasajero) + el conteo del resto
        return 1 + contarPasajerosRecursivo(indice + 1);
    }


    @Override
    public String toString() {
        return "[Código: " + codigoVuelo
                + " | Origen: " + origen
                + " | Destino: " + destino
                + " | Capacidad: " + listaPasajeros.size() + "/" + capacidadMaxima
                + " | En espera: " + listaEspera.size() + "]";
    }
}