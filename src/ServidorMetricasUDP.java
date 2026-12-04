import java.net.*;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {
    public static void main(String[] args) {
        final int PUERTO = 7070;

        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);

                String mensaje = new String(peticion.getData(), 0, peticion.getLength())
                        .trim().toUpperCase();
                System.out.println("Petición de " + peticion.getAddress() +
                        ":" + peticion.getPort() + " -> " + mensaje);

                // Responder
                String respuesta;
                switch (mensaje) {
                    case "TIME":
                        respuesta = OffsetDateTime.now().toString();
                        break;
                    case "RAM":
                        Runtime runtime = Runtime.getRuntime();
                        long libre = runtime.freeMemory();
                        long instalada = runtime.totalMemory();
                        long maxima = runtime.maxMemory();
                        respuesta = "RAM libre=" + (libre / 1024 / 1024) + " MB (" + libre + " bytes); " +
                                "instalada=" + (instalada / 1024 / 1024) + " MB (" + instalada + " bytes); " +
                                "maxima=" + (maxima / 1024 / 1024) + " MB (" + maxima + " bytes)";
                        break;
                    case "PING":
                        respuesta = "PONG";
                        break;
                    default:
                        respuesta = "ERROR: COMANDO_DESCONOCIDO";
                }

                byte[] respBytes = respuesta.getBytes();
                DatagramPacket respuestaPacket = new DatagramPacket(
                        respBytes, respBytes.length,
                        peticion.getAddress(), peticion.getPort());
                socket.send(respuestaPacket);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}