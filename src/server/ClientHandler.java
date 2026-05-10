package server;

import common.VideoInfo;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {

    private static final Logger logger = Logger.getLogger(ClientHandler.class.getName());

    private Socket clientSocket;
    private VideoCatalog catalog;
    private ServerStats stats;
    private Process streamProcess;
    private Process recordingProcess;

    public ClientHandler(Socket clientSocket, VideoCatalog catalog, ServerStats stats) {
        this.clientSocket = clientSocket;
        this.catalog = catalog;
        this.stats = stats;
    }

    @Override
    public void run() {
        logger.info("Νέο thread για Client: " + clientSocket.getInetAddress());

        StreamManager streamManager = new StreamManager();

        try {
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true
            );

            String message;

            while ((message = input.readLine()) != null) {
                logger.info("[" + clientSocket.getInetAddress() + "] Μήνυμα: " + message);

            if (message.equals("SPEED_TEST")) {
                    handleSpeedTest();
                    break;
                }
                else if (message.startsWith("GET_LIST")) {
                    handleGetList(message, output);
                }
                else if (message.startsWith("PLAY;")) {
                    handlePlayMessage(message, output, streamManager);
                }
                else if ("QUIT".equals(message)) {
                    logger.info("Ο Client αποσυνδέθηκε: " + clientSocket.getInetAddress());
                    stopStreams(streamManager);

                    break;
                }
                else {
                    output.println("ERROR;Άγνωστη εντολή");
                }
            }

            clientSocket.close();
            logger.info("Έκλεισε η σύνδεση με Client: " + clientSocket.getInetAddress());

        } catch (Exception e) {
            logger.warning("Σφάλμα στο ClientHandler: " + e.getMessage());
            e.printStackTrace();

            stopStreams(streamManager);
        }
    }

    private void handleSpeedTest() {
    try {
        logger.info("Ξεκίνησε speed test για Client: " + clientSocket.getInetAddress());

        OutputStream outputStream = clientSocket.getOutputStream();

        byte[] buffer = new byte[8192];

        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) (i % 256);
        }

        long startTime = System.currentTimeMillis();
        long duration = 5000; 

        while (System.currentTimeMillis() - startTime < duration) {
            outputStream.write(buffer);
        }

        outputStream.flush();

        logger.info("Ολοκληρώθηκε speed test για Client: " + clientSocket.getInetAddress());

        } catch (Exception e) {
            logger.warning("Σφάλμα στο speed test: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleGetList(String message, PrintWriter output) {
        try {
            String[] parts = message.split(";");

            if (parts.length == 3) {
                double bandwidthMbps = Double.parseDouble(parts[1]);
                String selectedFormat = parts[2];

                logger.info("Client bandwidth: " + bandwidthMbps + " Mbps");
                logger.info("Client selected format: " + selectedFormat);

                for (VideoInfo video : catalog.getVideosForClient(bandwidthMbps, selectedFormat)) {
                    output.println(video.getFileName());
                }

                output.println("END");
            } else {
                sendVideoList(output);
            }

        } catch (Exception e) {
            output.println("ERROR;Λάθος GET_LIST request");
            output.println("END");
            logger.warning("GET_LIST error: " + e.getMessage());
        }
    }

    private void sendVideoList(PrintWriter output) {
        for (VideoInfo video : catalog.getVideos()) {
            output.println(video.getFileName());
        }

        output.println("END");
    }

    private void handlePlayMessage(String message, PrintWriter output, StreamManager streamManager) {
        try {
            String[] parts = message.split(";");

            if (parts.length < 4) {
                output.println("ERROR;Λάθος μορφή εντολής PLAY");
                return;
            }

            String selectedFileName = parts[1];
            String protocol = parts[2];
            int streamingPort = Integer.parseInt(parts[3]);

            int recordingPort = -1;

            if (parts.length >= 5) {
                recordingPort = Integer.parseInt(parts[4]);
            }

            VideoInfo selectedVideo = catalog.findVideoByFileName(selectedFileName);

            if (selectedVideo == null) {
                output.println("ERROR;Το video δεν βρέθηκε");
                return;
            }

            String clientIp = clientSocket.getInetAddress().getHostAddress();

            logger.info("Ο Client επέλεξε video: " + selectedVideo.getFileName());
            logger.info("Πρωτόκολλο: " + protocol);
            logger.info("Αποστολή stream προς " + clientIp + ":" + streamingPort);
            stopStreams(streamManager);

            streamProcess = streamManager.startStream(
                    selectedVideo,
                    protocol,
                    clientIp,
                    streamingPort
            );

            if (recordingPort > 0) {
                logger.info("Αποστολή recording stream προς " + clientIp + ":" + recordingPort);

                recordingProcess = streamManager.startStream(
                        selectedVideo,
                        protocol,
                        clientIp,
                        recordingPort
                );
            }

            stats.logStreamingEvent(clientIp, selectedVideo, protocol, streamingPort);

            output.println("OK;Το streaming ξεκίνησε με " + protocol);

        } catch (Exception e) {
            output.println("ERROR;" + e.getMessage());
            logger.warning("Σφάλμα PLAY: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void stopStreams(StreamManager streamManager) {
        if (streamProcess != null && streamProcess.isAlive()) {
            streamManager.stopStream(streamProcess);
        }
        if (recordingProcess != null && recordingProcess.isAlive()) {
            streamManager.stopStream(recordingProcess);
        }
    }
}