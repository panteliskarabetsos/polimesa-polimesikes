package server;

import common.VideoInfo;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServerStats {

    private final String statsFilePath;

    public ServerStats(String statsFilePath) {
        this.statsFilePath = statsFilePath;
        createStatsFileIfNeeded();
    }

    private void createStatsFileIfNeeded() {
        try {
            File logsFolder = new File("logs");

            if (!logsFolder.exists()) {
                logsFolder.mkdirs();
            }

            File statsFile = new File(statsFilePath);

            if (!statsFile.exists()) {
                FileWriter writer = new FileWriter(statsFile, true);
                writer.write("timestamp,clientIp,fileName,resolution,format,protocol,port\n");
                writer.close();
            }

        } catch (IOException e) {
            System.out.println("Σφάλμα δημιουργίας stats file:");
            e.printStackTrace();
        }
    }

    public synchronized void logStreamingEvent(String clientIp, VideoInfo video, String protocol, int port) {
        try {
            FileWriter writer = new FileWriter(statsFilePath, true);

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            writer.write(
                    timestamp + "," +
                    clientIp + "," +
                    video.getFileName() + "," +
                    video.getResolution() + "," +
                    video.getFormat() + "," +
                    protocol + "," +
                    port + "\n"
            );

            writer.close();

        } catch (IOException e) {
            System.out.println("Σφάλμα εγγραφής στατιστικών:");
            e.printStackTrace();
        }
    }
}
