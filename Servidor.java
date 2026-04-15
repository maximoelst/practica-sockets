import java.io.*;
import java.net.*;
import java.util.Stack;

public class Servidor {

    public static void main(String[] args) {
        int puerto = 5000;
        System.out.println("=== SERVIDOR INICIADO - Esperando conexiones en puerto " + puerto + " ===");

        try (ServerSocket serverSocket = new ServerSocket(puerto)) {

            Socket clienteSocket = serverSocket.accept();
            System.out.println("[SERVIDOR] Cliente conectado: " + clienteSocket.getInetAddress());

            BufferedReader entrada = new BufferedReader(new InputStreamReader(clienteSocket.getInputStream()));
            PrintWriter salida = new PrintWriter(clienteSocket.getOutputStream(), true);

            String mensajeRecibido;

            while ((mensajeRecibido = entrada.readLine()) != null) {
                System.out.println("[LOG] Mensaje recibido: " + mensajeRecibido);

                if (mensajeRecibido.equalsIgnoreCase("salir")) {
                    salida.println("Conexion cerrada. Hasta luego!");
                    break;
                }

                if (mensajeRecibido.startsWith("*RESOLVE")) {
                    String respuesta = resolverExpresion(mensajeRecibido);
                    System.out.println("[LOG] Respuesta enviada: " + respuesta);
                    salida.println("RESULTADO: " + respuesta);
                } else {
                    String respuesta = "Servidor recibio: " + mensajeRecibido;
                    System.out.println("[LOG] Respuesta enviada: " + respuesta);
                    salida.println(respuesta);
                }
            }

            clienteSocket.close();
            System.out.println("[SERVIDOR] Conexion cerrada.");

        } catch (IOException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private static String resolverExpresion(String mensaje) {
        try {
            int inicio = mensaje.indexOf('"');
            int fin = mensaje.lastIndexOf('"');
            if (inicio == -1 || fin == -1 || inicio == fin) {
                return "Formato incorrecto. Usa: *RESOLVE \"expresion\"";
            }
            String expresion = mensaje.substring(inicio + 1, fin);
            double resultado = evaluar(expresion);
            return expresion + " = " + resultado;
        } catch (Exception e) {
            return "Error al calcular: " + e.getMessage();
        }
    }

    private static double evaluar(String expr) {
        expr = expr.replaceAll("\\s+", "");
        Stack<Double> numeros = new Stack<>();
        Stack<Character> operadores = new Stack<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i++));
                }
                numeros.push(Double.parseDouble(sb.toString()));
                continue;
            }
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                while (!operadores.isEmpty() && precedencia(operadores.peek()) >= precedencia(c)) {
                    numeros.push(aplicar(operadores.pop(), numeros.pop(), numeros.pop()));
                }
                operadores.push(c);
            }
            i++;
        }
        while (!operadores.isEmpty()) {
            numeros.push(aplicar(operadores.pop(), numeros.pop(), numeros.pop()));
        }
        return numeros.pop();
    }

    private static int precedencia(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private static double aplicar(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return a / b;
        }
        return 0;
    }
}
