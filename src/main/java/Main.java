// Main.java (Asumimos que no tiene una declaración de package)

import services.EstudianteServiceImplementService;
import services.Estudiantes;
import services.EstudianteService;
import services.EstudianteServiceImplementService; // Clase Proxy (Generada por WSDL)
import services.Notas;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.List;

/*
Autor: Dilan Salazar y Alexis González
Fecha: 28/11/2025
Descripción: Clase encargada de consumir el servidor SOAP de gestión de estudiantes.
*/
public class Main {
    public static void main(String[] args) throws IOException {
        // --- Inicialización de lector y servicio remoto ---
        BufferedReader br = new BufferedReader(new
                InputStreamReader(System.in));

        // Conexión remota usando el Proxy generado (Asegúrate de ejecutar 'mvn clean install' antes)
        EstudianteService service = new
                EstudianteServiceImplementService().getEstudianteServiceImplementPort();

        Long id, idBuscar;
        double n1, n2, n3, examen;
        String nombre, apellido, correo, direccion, telefono;
        int opcion;

        // --- Menú principal del sistema ---
        do {
            System.out.println("\n----- MENÚ DE OPCIONES -----");
            System.out.println("1. Registrar Estudiante");
            System.out.println("2. Calcular Notas");
            System.out.println("3. Listar Estudiantes");
            System.out.println("4. Buscar Estudiante por ID");
            System.out.println("5. Obtener Notas por ID de Estudiante");
            System.out.println("6. Salir");
            System.out.print("Ingrese una opción: ");

            try {
                String input = br.readLine();
                opcion = (input != null && !input.trim().isEmpty()) ? Integer.parseInt(input) : -1;
            } catch (NumberFormatException e) {
                opcion = -1;
                System.out.println("Error: Ingrese un número válido para la opción.");
            }

            // --- Control de opciones del menú ---
            switch (opcion) {
                case 1: // Registro de estudiantes
                    System.out.println("----- REGISTRAR ESTUDIANTE -----");
                    System.out.print("Nombre: ");
                    nombre = br.readLine();
                    System.out.print("Apellido: ");
                    apellido = br.readLine();
                    System.out.print("Correo: ");
                    correo = br.readLine();
                    System.out.print("Dirección: ");
                    direccion = br.readLine();
                    System.out.print("Teléfono: ");
                    telefono = br.readLine();

                    Estudiantes estudiante = new Estudiantes();
                    estudiante.setNombre(nombre);
                    estudiante.setApellido(apellido);
                    estudiante.setCorreo(correo);
                    estudiante.setDireccion(direccion);
                    estudiante.setTelefono(telefono);

                    Estudiantes registrado = service.estudiante(estudiante);
                    System.out.println("Estudiante registrado con ID: " + registrado.getIdEstudiante());
                    break;

                case 2: // Cálculo y registro de notas
                    System.out.println("----- CALCULAR NOTAS -----");
                    try {
                        System.out.print("ID del Estudiante: ");
                        id = Long.parseLong(br.readLine());
                        System.out.print("Nota 1: ");
                        n1 = Double.parseDouble(br.readLine());
                        System.out.print("Nota 2: ");
                        n2 = Double.parseDouble(br.readLine());
                        System.out.print("Nota 3: ");
                        n3 = Double.parseDouble(br.readLine());
                        System.out.print("Examen: ");
                        examen = Double.parseDouble(br.readLine());

                        Notas notasCalculadas = service.calcularNotas(id, n1, n2, n3, examen);

                        if (notasCalculadas != null) {
                            System.out.println("Promedio: " + notasCalculadas.getPromedio());
                            System.out.println("Estado: " + notasCalculadas.getEstado());
                        } else {
                            System.out.println("Estudiante no encontrado o las notas no se pudieron calcular.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Ingrese un número válido para el ID o las notas.");
                    }
                    break;

                case 3: // Listado general de estudiantes con notas
                    System.out.println("----- LISTADO DE ESTUDIANTES -----");
                    List<Estudiantes> lista = service.listar();
                    if (lista == null || lista.isEmpty()) {
                        System.out.println("No hay estudiantes registrados.");
                        break;
                    }
                    for (Estudiantes e : lista) {
                        System.out.println("ID: " + e.getIdEstudiante());
                        System.out.println("Nombre: " + e.getNombre());
                        System.out.println("Apellido: " + e.getApellido());
                        System.out.println("Correo: " + e.getCorreo());
                        System.out.println("Dirección: " + e.getDireccion());
                        System.out.println("Teléfono: " + e.getTelefono());

                        // ⭐ CORRECCIÓN: Llamar al servicio para obtener las notas por ID
                        // Esto soluciona el error 'Cannot resolve method getNotas'
                        Notas n = service.obtenerNotas(e.getIdEstudiante());

                        if (n != null) {
                            System.out.println(" > Promedio: " + n.getPromedio());
                            System.out.println(" > Estado: " + n.getEstado());
                        } else {
                            System.out.println(" > Notas no calculadas (o no encontradas en el servidor).");
                        }
                        System.out.println("--------------------");
                    }
                    break;

                case 4: // Búsqueda de estudiante por ID
                    System.out.println("----- BUSCAR POR ID -----");
                    try {
                        System.out.print("ID a buscar: ");
                        idBuscar = Long.parseLong(br.readLine());
                        Estudiantes estudianteEncontrado =
                                service.buscarPorId(idBuscar);
                        if (estudianteEncontrado != null) {
                            System.out.println("Estudiante encontrado:");
                            System.out.println("ID: " + estudianteEncontrado.getIdEstudiante());
                            System.out.println("Nombre: " + estudianteEncontrado.getNombre());
                            System.out.println("Apellido: " + estudianteEncontrado.getApellido());
                            System.out.println("Correo: " + estudianteEncontrado.getCorreo());
                            System.out.println("Dirección: " + estudianteEncontrado.getDireccion());
                            System.out.println("Teléfono: " + estudianteEncontrado.getTelefono());
                        } else {
                            System.out.println("Estudiante no encontrado.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Ingrese un número válido para el ID.");
                    }
                    break;

                case 5: // Obtención de notas mediante ID
                    System.out.println("----- OBTENER NOTAS POR ID --- --");
                    try {
                        System.out.print("ID del Estudiante: ");
                        idBuscar = Long.parseLong(br.readLine());
                        Notas notasObtenidas =
                                service.obtenerNotas(idBuscar);
                        if (notasObtenidas != null) {
                            System.out.println("Notas encontradas:");
                            System.out.println("Nota 1: " + notasObtenidas.getNota1());
                            System.out.println("Nota 2: " + notasObtenidas.getNota2());
                            System.out.println("Nota 3: " + notasObtenidas.getNota3());
                            System.out.println("Examen: " + notasObtenidas.getExamen());
                            System.out.println("Promedio: " + notasObtenidas.getPromedio());
                            System.out.println("Estado: " + notasObtenidas.getEstado());
                        } else {
                            System.out.println("Notas no encontradas para el ID o estudiante inexistente.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Ingrese un número válido para el ID.");
                    }
                    break; // Fin del case 5

                case 6: // Salida del sistema
                    System.out.println("Saliendo del sistema...");
                    break;

                default: // Opción inválida
                    if (opcion != -1) {
                        System.out.println("Opción no válida. Intente de nuevo.");
                    }
                    break;
            } // Fin del switch
        } while (opcion != 6); // Fin del do-while
    } // Fin del main
} // Fin de la clase Main