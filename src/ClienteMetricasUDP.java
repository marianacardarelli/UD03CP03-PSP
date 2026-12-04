import java.net.*;
import java.io.*;

public class ClienteMetricasUDP {
    public static void main(String[] args) {
        final String HOST = "127.0.0.1";
        final int PUERTO = 7070;

        try (DatagramSocket socket = new DatagramSocket();
             BufferedReader teclado = new BufferedReader(
                     new InputStreamReader(System.in))) {

            socket.setSoTimeout(3000);

            InetAddress direccion = InetAddress.getByName(HOST);
            byte[] buffer = new byte[1024];

            String linea;
            System.out.println("Cliente UDP de métricas. Servidor: " + HOST + ":" + PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");
            System.out.print("Comando> ");
            while ((linea = teclado.readLine()) != null) {
                linea = linea.trim().toUpperCase();
                if (linea.equals("SALIR")) break;

                // Enviar
                byte[] datos = linea.getBytes();
                DatagramPacket paquete = new DatagramPacket(
                        datos, datos.length, direccion, PUERTO);
                socket.send(paquete);

                // Recibir respuesta
                DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(respuesta);
                    String texto = new String(respuesta.getData(), 0, respuesta.getLength());
                    System.out.println("Respuesta: " + texto);
                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
                System.out.print("Comando> ");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}