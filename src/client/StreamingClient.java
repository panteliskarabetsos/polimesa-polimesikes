package client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class StreamingClient {

    public static void main(String[] args) {
        String serverHost = "localhost";
        int serverPort = 9000;
       int streamingPort = 5004 + (int)(Math.random() * 1000);

        try {
            Socket socket = new Socket(serverHost, serverPort);

            System.out.println("Streaming port Client: " + streamingPort);

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );

            Scanner scanner = new Scanner(System.in);

            output.println("GET_LIST");

            List<String> videos = new ArrayList<>();

            System.out.println();
            System.out.println("Λίστα διαθέσιμων videos:");

            String line;

            while ((line = input.readLine()) != null) {
                if ("END".equals(line)) {
                    break;
                }

                videos.add(line);
                System.out.println(videos.size() + ". " + line);
            }

            if (videos.isEmpty()) {
                System.out.println("Δεν υπάρχουν διαθέσιμα videos.");
                output.println("QUIT");
                socket.close();
                return;
            }

            System.out.println();
            System.out.print("Διάλεξε αριθμό video: ");

            int videoChoice = scanner.nextInt();

            if (videoChoice < 1 || videoChoice > videos.size()) {
                System.out.println("Λάθος επιλογή.");
                output.println("QUIT");
                socket.close();
                return;
            }

            String selectedVideo = videos.get(videoChoice - 1);

            System.out.println("Επέλεξες video: " + selectedVideo);

            System.out.println();
            System.out.println("Διάλεξε πρωτόκολλο μετάδοσης:");
            System.out.println("1. UDP");
            System.out.println("2. TCP");
            System.out.print("Επιλογή: ");

            int protocolChoice = scanner.nextInt();

            String protocol;

            if (protocolChoice == 1) {
                protocol = "UDP";
            } else if (protocolChoice == 2) {
                protocol = "TCP";
            } else {
                System.out.println("Λάθος επιλογή. Επιλέγεται αυτόματα UDP.");
                protocol = "UDP";
            }

            System.out.println("Επέλεξες πρωτόκολλο: " + protocol);

            PlayerManager playerManager = new PlayerManager();

            System.out.println("Ο Client ανοίγει ffplay και περιμένει stream...");
            playerManager.startPlayer(protocol, streamingPort);

            Thread.sleep(1000);

            output.println("PLAY;" + selectedVideo + ";" + protocol + ";" + streamingPort);

            String response = input.readLine();
            System.out.println("Απάντηση Server: " + response);

            System.out.println();
            System.out.println("Το video θα ανοίξει σε ξεχωριστό παράθυρο ffplay.");
            System.out.println("Πάτα Enter για να κλείσει ο Client.");

            scanner.nextLine();
            scanner.nextLine();

            playerManager.stopPlayer();

            output.println("QUIT");

            socket.close();
            System.out.println("Ο Client έκλεισε.");

        } catch (Exception e) {
            System.out.println("Σφάλμα στον Client:");
            e.printStackTrace();
        }
    }
}