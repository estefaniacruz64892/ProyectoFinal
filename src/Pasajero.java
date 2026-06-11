
public class Pasajero {

    private int id;
    private String nombre;
    private String documento;
    private String nacionalidad;

    // Constructor
    public Pasajero(int id, String nombre, String documento, String nacionalidad) {
        this.id = id;
        this.nombre = nombre;
        this.documento = documento;
        this.nacionalidad = nacionalidad;
    }

    // Getters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDocumento() { return documento; }
    public String getNacionalidad() { return nacionalidad; }


    @Override
    public String toString() {
        return "[ID: " + id + " | Nombre: " + nombre +
                " | Documento: " + documento +
                " | Nacionalidad: " + nacionalidad + "]";
    }
}