import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Scanner;


        // Lista global de todos los vuelos registrados
        static List<Vuelo> vuelos = new ArrayList<>();

        // Pila de historial: registra cada operación como texto
        static Deque<String> historialOperaciones = new ArrayDeque<>();

        // Contador para asignar IDs únicos a pasajeros
        static int contadorIdPasajero = 1;

        static Scanner scanner = new Scanner(System.in);


    public static void main(String[] args) {

        System.out.println("  Bienvenido al Sistema de Gestión Aerolínea");


        int opcion = -1;
        while (opcion != 0) {
            mostrarMenuPrincipal();
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1 -> menuVuelos();
                case 2 -> menuPasajerosReservas();
                case 3 -> menuListasEspera();
                case 4 -> menuHistorialDeshacer();
                case 5 -> menuReportes();
                case 0 -> System.out.println("\nUsted ha seleccionado la opción de salir");
                default -> System.out.println("Opción no válida. Intente de nuevo.");
            }
        }
    }


    // MENÚ PRINCIPAL


    static void mostrarMenuPrincipal() {
        System.out.println("\n MENÚ PRINCIPAL ");
        System.out.println("1. Gestionar Vuelos");
        System.out.println("2. Gestionar Pasajeros y Reservas");
        System.out.println("3. Listas de Espera (");
        System.out.println("4. Historial y Deshacer ");
        System.out.println("5. Reportes ");
        System.out.println("0. Salir");
        System.out.println("----------------------------------");
    }

    // 1: Gestión de Vuelos


    static void menuVuelos() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n Gestionar Vuelos ");
            System.out.println("1. Registrar nuevo vuelo");
            System.out.println("2. Listar todos los vuelos");
            System.out.println("3. Buscar vuelo por código");
            System.out.println("0. Volver al menú principal");
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> registrarVuelo();
                case 2 -> listarVuelos();
                case 3 -> buscarVueloPorCodigo();
                case 0 -> {}
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // Registra un nuevo vuelo solicitando datos por consola.
    static void registrarVuelo() {
        System.out.println("\n Registrar Nuevo Vuelo ");
        String codigo = leerTexto("Código del vuelo: ");

        // Verificar que el código no esté repetido
        if (buscarVueloPorCodigoRec(vuelos, codigo, 0) != null) {
            System.out.println("Ya existe un vuelo con ese código.");
            return;
        }

        String origen    = leerTexto("Origen: ");
        String destino   = leerTexto("Destino: ");
        int capacidad    = leerEnteroPositivo("Capacidad máxima de pasajeros: ");

        Vuelo nuevo = new Vuelo(codigo, origen, destino, capacidad);
        vuelos.add(nuevo);
        System.out.println("Vuelo registrado: " + nuevo);
    }

    // Muestra todos los vuelos registrados.
    static void listarVuelos() {
        System.out.println("\n Lista de Vuelos ");
        if (vuelos.isEmpty()) {
            System.out.println("No hay vuelos registrados.");
            return;
        }
        for (int i = 0; i < vuelos.size(); i++) {
            System.out.println((i + 1) + ". " + vuelos.get(i));
        }
    }

    // Menú: busca un vuelo por código usando el metodo recursivo de esta clase.
    static void buscarVueloPorCodigo() {
        System.out.println("\n-- Buscar Vuelo por Código --");
        String codigo = leerTexto("Ingrese el código del vuelo: ");

        Vuelo encontrado = buscarVueloPorCodigoRec(vuelos, codigo, 0);

        if (encontrado != null) {
            System.out.println("Vuelo encontrado: " + encontrado);
        } else {
            System.out.println("No se encontró ningún vuelo con el código: " + codigo);
        }
    }

    // -------------------------------------------------------
    // 2: Pasajeros y Reservas


    static void menuPasajerosReservas() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n Gestionar Pasajeros y Reservas ");
            System.out.println("1. Registrar pasajero en un vuelo (crear reserva)");
            System.out.println("2. Cancelar reserva de pasajero en un vuelo");
            System.out.println("3. Mostrar lista de pasajeros de un vuelo");
            System.out.println("4. Mostrar lista de espera de un vuelo");
            System.out.println("0. Volver al menú principal");
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> registrarPasajeroEnVuelo();
                case 2 -> cancelarReserva();
                case 3 -> mostrarPasajerosDeVuelo();
                case 4 -> mostrarListaEsperaDeVuelo();
                case 0 -> {}
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    //Registra un pasajero en un vuelo.

    static void registrarPasajeroEnVuelo() {
        System.out.println("\n-- Registrar Pasajero en Vuelo --");

        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        System.out.println("\nDatos del pasajero:");
        String nombre       = leerTexto("Nombre: ");
        String documento    = leerTexto("Número de documento: ");
        String nacionalidad = leerTexto("Nacionalidad: ");

        Pasajero pasajero = new Pasajero(contadorIdPasajero++, nombre, documento, nacionalidad);

        if (!vuelo.estaLleno()) {
            // Hay cupo: reserva confirmada
            vuelo.agregarPasajeroConfirmado(pasajero);
            historialOperaciones.push("RESERVA:" + documento + ":" + vuelo.getCodigoVuelo());
            System.out.println("Reserva confirmada para " + nombre + " en vuelo " + vuelo.getCodigoVuelo());
        } else {
            // Vuelo lleno: va a la cola de espera
            vuelo.agregarAEspera(pasajero);
            historialOperaciones.push("ESPERA:" + documento + ":" + vuelo.getCodigoVuelo());
            System.out.println(" El vuelo está lleno. " + nombre + " fue agregado a la lista de espera.");
        }
    }

    //Cancela la reserva de un pasajero.

    static void cancelarReserva() {
        System.out.println("\n Cancelar Reserva ");

        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        String documento = leerTexto("Documento del pasajero a cancelar: ");

        boolean eliminado = vuelo.eliminarPasajero(documento);
        if (!eliminado) {
            System.out.println("No se encontró un pasajero con ese documento en el vuelo.");
            return;
        }

        historialOperaciones.push("CANCELACION:" + documento + ":" + vuelo.getCodigoVuelo());
        System.out.println("Reserva cancelada.");

        // Promover automáticamente al primero de la cola de espera
        Pasajero promovido = vuelo.procesarSiguienteEnEspera();
        if (promovido != null) {
            historialOperaciones.push("RESERVA:" + promovido.getDocumento() + ":" + vuelo.getCodigoVuelo());
            System.out.println(" " + promovido.getNombre() + " (lista de espera) fue promovido a reserva confirmada.");
        } else {
            System.out.println("No hay pasajeros en lista de espera para este vuelo.");
        }
    }

    // Muestra la lista de pasajeros confirmados de un vuelo.
    static void mostrarPasajerosDeVuelo() {
        System.out.println("\n Pasajeros Confirmados ");
        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        List<Pasajero> lista = vuelo.getListaPasajeros();
        if (lista.isEmpty()) {
            System.out.println("No hay pasajeros confirmados en este vuelo.");
        } else {
            System.out.println("Pasajeros en vuelo " + vuelo.getCodigoVuelo() + ":");
            for (int i = 0; i < lista.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + lista.get(i));
            }
        }
    }

    // Muestra la lista de espera de un vuelo. /
    static void mostrarListaEsperaDeVuelo() {
        System.out.println("\n Lista de Espera ");
        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        if (vuelo.getListaEspera().isEmpty()) {
            System.out.println("No hay pasajeros en lista de espera para este vuelo.");
        } else {
            System.out.println("Lista de espera del vuelo " + vuelo.getCodigoVuelo() + ":");
            int pos = 1;
            for (Pasajero p : vuelo.getListaEspera()) {
                System.out.println("  " + pos++ + ". " + p);
            }
        }
    }

    // -----------------------------------------------------------
    // 3: Listas de Espera

    static void menuListasEspera() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n Listas de Espera ");
            System.out.println("1. Agregar pasajero a lista de espera manualmente");
            System.out.println("2. Procesar lista de espera de un vuelo");
            System.out.println("0. Volver al menú principal");
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> agregarAListaEsperaManual();
                case 2 -> procesarListaEspera();
                case 0 -> {}
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // Agrega un pasajero directamente a la cola de espera de un vuelo.
    static void agregarAListaEsperaManual() {
        System.out.println("\n Agregar a Lista de Espera ");
        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        String nombre       = leerTexto("Nombre del pasajero: ");
        String documento    = leerTexto("Número de documento: ");
        String nacionalidad = leerTexto("Nacionalidad: ");

        Pasajero p = new Pasajero(contadorIdPasajero++, nombre, documento, nacionalidad);
        vuelo.agregarAEspera(p);
        historialOperaciones.push("ESPERA:" + documento + ":" + vuelo.getCodigoVuelo());
        System.out.println( nombre + " fue agregado a la lista de espera del vuelo " + vuelo.getCodigoVuelo());
    }

    // Saca al primero de la cola de espera y lo mueve a la lista confirmada

    static void procesarListaEspera() {
        System.out.println("\n Procesar Lista de Espera ");
        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        if (vuelo.estaLleno()) {
            System.out.println("El vuelo sigue lleno. Cancele una reserva primero.");
            return;
        }

        Pasajero promovido = vuelo.procesarSiguienteEnEspera();
        if (promovido != null) {
            historialOperaciones.push("RESERVA:" + promovido.getDocumento() + ":" + vuelo.getCodigoVuelo());
            System.out.println(promovido.getNombre() + " fue promovido de la lista de espera a reserva confirmada.");
        } else {
            System.out.println("La lista de espera está vacía para este vuelo.");
        }
    }

    // ---------------------------------------------------
    // 4: Historial y Deshacer


    static void menuHistorialDeshacer() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\nHistorial y Deshacer ");
            System.out.println("1. Ver historial de operaciones");
            System.out.println("2. Deshacer última operación ");
            System.out.println("0. Volver al menú principal");
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> verHistorial();
                case 2 -> deshacerUltimaOperacion();
                case 0 -> {}
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // Muestra el contenido actual de la pila de historial (sin modificarla).
    static void verHistorial() {
        System.out.println("\n Historial de Operaciones ");
        if (historialOperaciones.isEmpty()) {
            System.out.println("No hay operaciones registradas.");
            return;
        }
        int num = 1;
        for (String op : historialOperaciones) {
            System.out.println("  " + num++ + ". " + op);
        }
        System.out.println("(La operación 1 es la más reciente)");
    }

    // Deshace la última operación registrada:
                // RESERVA    -> elimina al pasajero de la lista confirmada
     // CANCELACION -> informa que no se puede revertir automáticamente
     //ESPERA     -> quita al pasajero de la cola de espera

    static void deshacerUltimaOperacion() {
        System.out.println("\nDeshacer Última Operación ");

        if (historialOperaciones.isEmpty()) {
            System.out.println("No hay operaciones para deshacer.");
            return;
        }

        String ultimaOp = historialOperaciones.pop();
        System.out.println("Deshaciendo: " + ultimaOp);

        String[] partes = ultimaOp.split(":");
        if (partes.length < 3) {
            System.out.println("Formato de operación no reconocido.");
            return;
        }

        String tipo        = partes[0];
        String documento   = partes[1];
        String codigoVuelo = partes[2];

        // Buscar el vuelo involucrado
        Vuelo vuelo = buscarVueloPorCodigoRec(vuelos, codigoVuelo, 0);
        if (vuelo == null) {
            System.out.println("No se encontró el vuelo " + codigoVuelo + ". No se puede revertir.");
            return;
        }

        switch (tipo) {
            case "RESERVA" -> {
                boolean eliminado = vuelo.eliminarPasajero(documento);
                if (eliminado) {
                    System.out.println(" Reserva del documento " + documento + " en vuelo " + codigoVuelo + " fue deshecha.");
                } else {
                    System.out.println("El pasajero ya no estaba en la lista confirmada.");
                }
            }
            case "CANCELACION" -> {
                System.out.println("Las cancelaciones no se revierten automáticamente. Puede volver a registrar al pasajero.");
            }
            case "ESPERA" -> {
                boolean quitado = vuelo.getListaEspera().removeIf(p -> p.getDocumento().equals(documento));
                if (quitado) {
                    System.out.println("Pasajero con documento " + documento + " fue quitado de la lista de espera.");
                } else {
                    System.out.println("El pasajero no estaba en la lista de espera.");
                }
            }
            default -> System.out.println("Tipo de operación desconocido: " + tipo);
        }
    }

    // ------------------------------------------
    // 5: Reportes (Recursividad)


    static void menuReportes() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\nReportes ");
            System.out.println("1. Contar pasajeros de un vuelo ");
            System.out.println("2. Contar pasajeros por destino en todos los vuelos ");
            System.out.println("3. Buscar pasajero por documento en todos los vuelos ");
            System.out.println("0. Volver al menú principal");
            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> reporteContarPasajerosVuelo();
                case 2 -> reporteContarPasajerosPorDestino();
                case 3 -> reporteBuscarPasajeroPorDocumento();
                case 0 -> {}
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    //Llama al metodo recursivo de la clase Vuelo para contar sus pasajeros.
    static void reporteContarPasajerosVuelo() {
        System.out.println("\n Contar Pasajeros en Vuelo  ");
        Vuelo vuelo = seleccionarVuelo();
        if (vuelo == null) return;

        int total = vuelo.contarPasajerosRecursivo(0);
        System.out.println("Total de pasajeros confirmados en vuelo " + vuelo.getCodigoVuelo() + ": " + total);
    }

    //Llama al metodo recursivo de esta clase para contar pasajeros por destino.
    static void reporteContarPasajerosPorDestino() {
        System.out.println("\n-- Contar Pasajeros por Destino  --");
        String destino = leerTexto("Ingrese el destino: ");

        int total = contarPasajerosPorDestinoRec(vuelos, destino, 0);
        System.out.println("Total de pasajeros que viajan a '" + destino + "': " + total);
    }

    // Llama al metodo recursivo de esta clase para buscar un pasajero por documento.
    static void reporteBuscarPasajeroPorDocumento() {
        System.out.println("\n-- Buscar Pasajero por Documento  --");
        String documento = leerTexto("Número de documento: ");

        Pasajero encontrado = buscarPasajeroPorDocumentoRec(vuelos, documento, 0);

        if (encontrado != null) {
            System.out.println(" Pasajero encontrado: " + encontrado);
        } else {
            System.out.println("No se encontró ningún pasajero con el documento: " + documento);
        }
    }


    // Busca un vuelo por código en la lista global de vuelos.

    static Vuelo buscarVueloPorCodigoRec(List<Vuelo> lista, String codigo, int indice) {
        // Caso base: llegamos al final sin encontrar nada
        if (indice >= lista.size()) {
            return null;
        }
        // Si el vuelo actual coincide con el código, lo retornamos
        if (lista.get(indice).getCodigoVuelo().equalsIgnoreCase(codigo)) {
            return lista.get(indice);
        }
        // Caso recursivo: buscar en el resto de la lista
        return buscarVueloPorCodigoRec(lista, codigo, indice + 1);
    }

    //Cuenta cuántos pasajeros confirmados tienen como destino el indicado, recorriendo todos los vuelos.

    static int contarPasajerosPorDestinoRec(List<Vuelo> lista, String destino, int indice) {
        // Caso base: no quedan vuelos que revisar
        if (indice >= lista.size()) {
            return 0;
        }

        Vuelo actual = lista.get(indice);
        int pasajerosAqui = 0;

        // Si el destino del vuelo actual coincide, contamos sus pasajeros
        if (actual.getDestino().equalsIgnoreCase(destino)) {
            pasajerosAqui = actual.getListaPasajeros().size();
        }

        // Caso recursivo: este vuelo + el resto de vuelos
        return pasajerosAqui + contarPasajerosPorDestinoRec(lista, destino, indice + 1);
    }

    //Busca un pasajero por documento recorriendo todos los vuelos y sus listas de pasajeros confirmados.

    static Pasajero buscarPasajeroPorDocumentoRec(List<Vuelo> lista, String documento, int indice) {
        // Caso base: no quedan vuelos que revisar
        if (indice >= lista.size()) {
            return null;
        }

        // Buscar el pasajero dentro del vuelo actual
        Pasajero encontrado = lista.get(indice).buscarPasajeroEnVuelo(documento);

        // Si lo encontramos en este vuelo, lo retornamos
        if (encontrado != null) {
            return encontrado;
        }

        // Caso recursivo: buscar en el resto de los vuelos
        return buscarPasajeroPorDocumentoRec(lista, documento, indice + 1);
    }

    //Muestra la lista de vuelos y pide al usuario que seleccione uno.
    //Retorna el Vuelo elegido, o null si no hay vuelos o la selección es inválida.

    static Vuelo seleccionarVuelo() {
        if (vuelos.isEmpty()) {
            System.out.println("No hay vuelos registrados. Registre uno primero.");
            return null;
        }
        System.out.println("Vuelos disponibles:");
        for (int i = 0; i < vuelos.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + vuelos.get(i));
        }
        int num = leerEntero("Seleccione el número del vuelo: ");
        if (num < 1 || num > vuelos.size()) {
            System.out.println("Número fuera de rango.");
            return null;
        }
        return vuelos.get(num - 1);
    }

    // Lee un String no vacío desde la consola.
    static String leerTexto(String mensaje) {
        String valor = "";
        while (valor.trim().isEmpty()) {
            System.out.print(mensaje);
            valor = scanner.nextLine();
        }
        return valor.trim();
    }

    // Lee un entero desde la consola. Pide de nuevo si la entrada no es numérica.
    static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = scanner.nextLine();
            try {
                return Integer.parseInt(entrada.trim());
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número entero válido.");
            }
        }
    }

    //Lee un entero estrictamente positivo (mayor que 0) desde la consola.
    static int leerEnteroPositivo(String mensaje) {
        int valor;
        do {
            valor = leerEntero(mensaje);
            if (valor <= 0) System.out.println("El valor debe ser mayor que 0.");
        } while (valor <= 0);
        return valor;
    }
