package loadbalancer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class LoadBalancer {

    private static final int LOAD_BALANCER_PORT = 8000;

    // Οι διαθέσιμοι Streaming Servers
    private static final String[] SERVER_HOSTS = {"localhost", "localhost"};
    private static final int[] SERVER_PORTS = {9000, 9001};

    // Δείχνει ποιος Server θα δοθεί στον επόμενο Client
    private static int nextServerIndex = 0;

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(LOAD_BALANCER_PORT);

            System.out.println("Load Balancer started on port " + LOAD_BALANCER_PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream())
                );

                PrintWriter output = new PrintWriter(
                        clientSocket.getOutputStream(),
                        true
                );

                String message = input.readLine();

                if ("GET_SERVER".equals(message)) {
                    String selectedServer = getNextServer();

                    System.out.println("Client assigned to: " + selectedServer);

                    output.println(selectedServer);
                } else {
                    output.println("ERROR;Unknown request");
                }

                clientSocket.close();
            }

        } catch (Exception e) {
            System.out.println("Load Balancer error:");
            e.printStackTrace();
        }
    }

    private static synchronized String getNextServer() {
        String host = SERVER_HOSTS[nextServerIndex];
        int port = SERVER_PORTS[nextServerIndex];

        nextServerIndex++;

        if (nextServerIndex >= SERVER_PORTS.length) {
            nextServerIndex = 0;
        }

        return "SERVER;" + host + ";" + port;
    }
}