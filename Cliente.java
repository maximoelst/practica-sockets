import java.io.*;        // Para leer y escribir datos (streams)
import java.net.*;       // Para usar Socket (conexión de red)
import java.util.Scanner; // Para leer lo que escribe el usuario por teclado

public class Cliente {

    public static void main(String[] args) {
        String host = "localhost"; // Dirección del servidor (misma PC)
        int puerto = 5000;         // Tiene que coincidir con el puerto del Servidor

        System.out.println("=== CLIENTE INICIADO - Conectando al servidor ===");
        System.out.println("Podes escribir mensajes normales o usar: *RESOLVE \"expresion\"");
        System.out.println("Escribi 'salir' para terminar la conexion.");
        System.out.println("=================================================");

        // Socket es el "enchufe" que conecta al servidor
        try (Socket socket = new Socket(host, puerto)) {

            System.out.println("[CLIENTE] Conectado al servidor.");

            // entradaServidor: para LEER las respuestas que manda el servidor
            BufferedReader entradaServidor = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // salidaServidor: para ENVIAR mensajes al servidor
            PrintWriter salidaServidor = new PrintWriter(socket.getOutputStream(), true);

            // para leer lo que escribe el usuario en consola
            Scanner teclado = new Scanner(System.in);

            String mensajeUsuario;

            // Bucle infinito: se repite hasta que el usuario escriba "salir"
            while (true) {
                System.out.print("Vos: ");
                mensajeUsuario = teclado.nextLine(); // Lee lo que escribe el usuario

                salidaServidor.println(mensajeUsuario); // Envía el mensaje al servidor

                // Espera y muestra la respuesta del servidor
                String respuesta = entradaServidor.readLine();
                System.out.println("Servidor: " + respuesta);

                // Si el usuario escribió "salir", terminamos el bucle
                if (mensajeUsuario.equalsIgnoreCase("salir")) {
                    System.out.println("[CLIENTE] Conexion terminada.");
                    break;
                }
            }

        } catch (IOException e) {
            // Si el servidor no está corriendo, cae acá
            System.out.println("[ERROR] No se pudo conectar al servidor: " + e.getMessage());
        }
    }
}