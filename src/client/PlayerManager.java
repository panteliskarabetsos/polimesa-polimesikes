package client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PlayerManager {

    private Process playerProcess;

    public void startPlayer(String protocol, int port) throws IOException {
        List<String> command = new ArrayList<>();

        command.add("ffplay");
        command.add("-autoexit");

        if (protocol.equalsIgnoreCase("UDP")) {
            command.add("udp://@:" + port + "?fifo_size=1000000&overrun_nonfatal=1");
        }

        else if (protocol.equalsIgnoreCase("TCP")) {
            command.add("tcp://@:" + port + "?listen");
        }

        else if (protocol.equalsIgnoreCase("RTP/UDP")) {
            command.add("-protocol_whitelist");
            command.add("file,udp,rtp");
            command.add("rtp://0.0.0.0:" + port);
        }
        else {
            throw new IllegalArgumentException("Unsupported protocol: " + protocol);
        }

        System.out.println("Starting ffplay with command:");
        System.out.println(String.join(" ", command));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.inheritIO();

        playerProcess = builder.start();
    }

    public void stopPlayer() {
        if (playerProcess != null && playerProcess.isAlive()) {
            playerProcess.destroy();
            System.out.println("ffplay stopped.");
        }
    }
}