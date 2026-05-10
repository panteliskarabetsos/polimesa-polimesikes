package client;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RecorderManager {

    private Process recorderProcess;
    public String startRecording(String protocol, int port, String videoName) throws IOException {
        File recordingsFolder = new File("recordings");
        if (!recordingsFolder.exists()) {
            recordingsFolder.mkdirs();
        }

        String cleanVideoName = videoName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String outputFile = "recordings/" + cleanVideoName + "_" + System.currentTimeMillis() + ".ts";
        List<String> command = new ArrayList<>();

        command.add("ffmpeg");
        command.add("-y");
        command.add("-i");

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

        command.add("-c");
        command.add("copy");
        command.add(outputFile);

        System.out.println("Starting recording with command:");
        System.out.println(String.join(" ", command));
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.inheritIO();
        recorderProcess = builder.start();
        return outputFile;
    }

    public void stopRecording() {
        if (recorderProcess != null && recorderProcess.isAlive()) {
            recorderProcess.destroy();
            System.out.println("Recording stopped.");
        }
    }
}