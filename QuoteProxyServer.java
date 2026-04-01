import java.net.*;
import java.util.Scanner;

public class EchoServer {
    public static void main(String[] args) throws Exception {
        // Create a socket to listen on port 5000
        DatagramSocket socket = new DatagramSocket(5000);

        // Buffer to hold raw bytes of incoming packet
        byte[] buffer = new byte[1024];

        System.out.println("Quote Proxy Server is listening on port 5000...");

        while (true) {
            // Create DatagramPacket for incoming packet
            DatagramPacket incomingPacket = new DatagramPacket(buffer, buffer.length);

            // Receive packet once a client sends a message to port 5000
            socket.receive(incomingPacket);

            // Convert bytes into string
            String received = new String(incomingPacket.getData(), 0, incomingPacket.getLength());
            System.out.println("Received message: " + received);

            // Open HTTP connection to API via URL stream
            // Fetch incoming data
            Scanner s = new Scanner(new URL("http://api.quotable.io/random?tags=technology").openStream());
            String webData = s.useDelimiter("\\A").next();
            s.close();

            // Convert JSON string to bytes
            byte[] responseData = webData.getBytes();

            // Create DatagramPacket for response
            // Get destination address and port from incomingPacket
            DatagramPacket responsePacket = new DatagramPacket(
                    responseData,
                    responseData.length,
                    incomingPacket.getAddress(),
                    incomingPacket.getPort()
            );

            // Send quote to client
            socket.send(responsePacket);
        }
    }
}
