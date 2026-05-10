package server;

import common.VideoInfo;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class StreamingServer {

    private static final Logger logger = Logger.getLogger(StreamingServer.class.getName());

    public static void main(String[] args) {
        setupLogger();
        int port = 9000;

        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        VideoCatalog catalog = new VideoCatalog("videos");
        catalog.scanVideos();

        VideoConverter converter = new VideoConverter();
        converter.createMissingResolutions(catalog);
        catalog.scanVideos();
        ServerStats stats = new ServerStats("logs/stats.csv");

        logger.info("Ο Server ξεκίνησε.");
        System.out.println("Ο Server ξεκίνησε.");
        System.out.println("Διαθέσιμα videos:");
        for (VideoInfo video : catalog.getVideos()) {
            System.out.println("- " + video.getFileName());
            logger.info("Διαθέσιμο video: " + video.getFileName());
        }

        try {
            ServerSocket serverSocket = new ServerSocket(port);

            System.out.println("Ο Server ακούει στο port " + port);
            logger.info("Ο Server ακούει στο port " + port);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Συνδέθηκε νέος Client: " + clientSocket.getInetAddress());
                logger.info("Συνδέθηκε νέος Client: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket, catalog, stats);
                Thread clientThread = new Thread(handler);
                clientThread.start();
            }

        } catch (Exception e) {
            logger.warning("Σφάλμα στον Server: " + e.getMessage());
            System.out.println("Σφάλμα στον Server:");
            e.printStackTrace();
        }
    }

    private static void setupLogger() {
        try {
            File logsFolder = new File("logs");
            if (!logsFolder.exists()) {
                logsFolder.mkdirs();
            }
            FileHandler fileHandler = new FileHandler("logs/server.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setUseParentHandlers(true);

        } catch (IOException e) {
            System.out.println("Δεν ήταν δυνατή η ρύθμιση του Logger.");
            e.printStackTrace();
        }
    }
}