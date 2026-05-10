package client;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.io.InputStream;
import java.util.Locale;

public class StreamingClientGUI extends JFrame {

    private static final String DEFAULT_SERVER_HOST = "localhost";
    private static final int DEFAULT_SERVER_PORT = 9000;

    private static final String LOAD_BALANCER_HOST = "localhost";
    private static final int LOAD_BALANCER_PORT = 8000;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private DefaultListModel<String> videoListModel;
    private JList<String> videoList;

    private JComboBox<String> protocolBox;
    private JComboBox<String> formatBox;
    private JTextField bandwidthField;

    private JCheckBox recordCheckBox;

    private JTextArea logArea;
    private JButton speedTestButton;
    private JButton loadVideosButton;
    private JButton startButton;
    private JButton stopButton;
    private JButton openRecordingsButton;
    private PlayerManager playerManager;
    private RecorderManager recorderManager;

    private int streamingPort;
    private int recordingPort;
    private String selectedServerHost;
    private int selectedServerPort;

    public StreamingClientGUI() {
        setupWindow();
        createComponents();
        createLayout();
        connectButtons();

        playerManager = new PlayerManager();
        recorderManager = new RecorderManager();

        streamingPort = 5004 + (int) (Math.random() * 1000);
        recordingPort = 7000 + (int) (Math.random() * 1000);

        appendLog("GUI Client started.");
        appendLog("Streaming port: " + streamingPort);
        appendLog("Recording port: " + recordingPort);
    }

    private void setupWindow() {
        setTitle("ΠOΛΥΜΕΣΑ ΚΑΙ ΠΟΛΥΜΕΣΙΚΕΣ - STREAMING CLIENT");
        setSize(750, 550);
        setMinimumSize(new Dimension(700, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void createComponents() {
        videoListModel = new DefaultListModel<>();
        videoList = new JList<>(videoListModel);

        protocolBox = new JComboBox<>(new String[]{"UDP", "TCP", "RTP/UDP"});
        formatBox = new JComboBox<>(new String[]{"mp4", "mkv", "avi"});

        bandwidthField = new JTextField("2.0", 5);

        recordCheckBox = new JCheckBox("Record stream");

        logArea = new JTextArea();
        logArea.setEditable(false);
    }

    private void createLayout() {
        speedTestButton = new JButton("Run Speed Test");
        loadVideosButton = new JButton("Load Videos");
        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        openRecordingsButton = new JButton("Recordings");

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left controls panel
        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.setPreferredSize(new Dimension(180, 400));

        controlsPanel.add(new JLabel("Bandwidth Mbps:"));
        controlsPanel.add(bandwidthField);
        controlsPanel.add(Box.createVerticalStrut(10));

        controlsPanel.add(new JLabel("Format:"));
        controlsPanel.add(formatBox);
        controlsPanel.add(Box.createVerticalStrut(10));

        controlsPanel.add(new JLabel("Protocol:"));
        controlsPanel.add(protocolBox);
        controlsPanel.add(Box.createVerticalStrut(10));

        controlsPanel.add(recordCheckBox);
        controlsPanel.add(Box.createVerticalStrut(15));

        loadVideosButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        startButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        stopButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        openRecordingsButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlsPanel.add(speedTestButton);
        controlsPanel.add(loadVideosButton);
        controlsPanel.add(Box.createVerticalStrut(5));
        controlsPanel.add(startButton);
        controlsPanel.add(Box.createVerticalStrut(5));
        controlsPanel.add(stopButton);
        controlsPanel.add(Box.createVerticalStrut(5));
        controlsPanel.add(openRecordingsButton);

        // Center video list
        JPanel videoPanel = new JPanel(new BorderLayout());
        videoPanel.add(new JLabel("Available Videos:"), BorderLayout.NORTH);
        videoPanel.add(new JScrollPane(videoList), BorderLayout.CENTER);

        // Bottom log area
        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setPreferredSize(new Dimension(700, 130));

        mainPanel.add(controlsPanel, BorderLayout.WEST);
        mainPanel.add(videoPanel, BorderLayout.CENTER);
        mainPanel.add(logScrollPane, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void connectButtons() {
        speedTestButton.addActionListener(e -> runSpeedTest());
        loadVideosButton.addActionListener(e -> loadVideos());
        startButton.addActionListener(e -> startStreaming());
        stopButton.addActionListener(e -> stopStreaming());
        openRecordingsButton.addActionListener(e -> openRecordingsFolder());
    }

    private void runSpeedTest() {
    new Thread(() -> {
        try {
            appendLog("Starting 5-second speed test...");

            String serverHost;
            int serverPort;

            if (selectedServerHost != null) {
                serverHost = selectedServerHost;
                serverPort = selectedServerPort;
            } else {
                String[] serverInfo = getServerFromLoadBalancer();

                serverHost = serverInfo[0];
                serverPort = Integer.parseInt(serverInfo[1]);

                selectedServerHost = serverHost;
                selectedServerPort = serverPort;
            }

            appendLog("Speed test server: " + selectedServerHost + ":" + selectedServerPort);

            double mbps = performSpeedTest(selectedServerHost, selectedServerPort);

            String result = String.format(Locale.US, "%.2f", mbps);

            SwingUtilities.invokeLater(() -> bandwidthField.setText(result));

            appendLog("Speed test result: " + result + " Mbps");

            } catch (Exception ex) {
                appendLog("Speed test error: " + ex.getMessage());
            }
        }).start();
    }

    private double performSpeedTest(String serverHost, int serverPort) throws Exception {
        Socket speedSocket = new Socket(serverHost, serverPort);

        PrintWriter speedOutput = new PrintWriter(
                speedSocket.getOutputStream(),
                true
        );

        InputStream speedInput = speedSocket.getInputStream();

        speedOutput.println("SPEED_TEST");

        byte[] buffer = new byte[8192];

        long totalBytes = 0;

        long startTime = System.nanoTime();

        int bytesRead;

        while ((bytesRead = speedInput.read(buffer)) != -1) {
            totalBytes += bytesRead;
        }

        long endTime = System.nanoTime();

        speedSocket.close();

        double seconds = (endTime - startTime) / 1_000_000_000.0;

        return (totalBytes * 8.0) / seconds / 1_000_000.0;
    }

    private void loadVideos() {
        new Thread(() -> {
            try {
                closeConnection();

                String[] serverInfo = getServerFromLoadBalancer();

                String serverHost = serverInfo[0];
                int serverPort = Integer.parseInt(serverInfo[1]);

                appendLog("Selected Server: " + serverHost + ":" + serverPort);

                socket = new Socket(serverHost, serverPort);

                input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                );

                output = new PrintWriter(
                        socket.getOutputStream(),
                        true
                );

                appendLog("Connected to Server.");

                String bandwidth = bandwidthField.getText();
                String format = (String) formatBox.getSelectedItem();

                String request = "GET_LIST;" + bandwidth + ";" + format;

                appendLog("Request: " + request);

                output.println(request);

                SwingUtilities.invokeLater(() -> videoListModel.clear());

                String line;

                while ((line = input.readLine()) != null) {
                    if ("END".equals(line)) {
                        break;
                    }

                    if (line.startsWith("ERROR")) {
                        appendLog(line);
                        break;
                    }

                    String videoName = line;

                    SwingUtilities.invokeLater(() -> {
                        videoListModel.addElement(videoName);
                    });
                }

                appendLog("Video list loaded.");

            } catch (Exception ex) {
                appendLog("Error while loading videos: " + ex.getMessage());
            }
        }).start();
    }

    private void startStreaming() {
        new Thread(() -> {
            try {
                if (socket == null || socket.isClosed() || output == null) {
                    appendLog("Please load videos first.");
                    return;
                }

                String selectedVideo = videoList.getSelectedValue();

                if (selectedVideo == null) {
                    appendLog("Please select a video.");
                    return;
                }

                String protocol = (String) protocolBox.getSelectedItem();
                boolean recordEnabled = recordCheckBox.isSelected();

                appendLog("Selected video: " + selectedVideo);
                appendLog("Selected protocol: " + protocol);

                // Πρώτα ανοίγουμε το ffplay για προβολή
                appendLog("Starting ffplay...");
                playerManager.startPlayer(protocol, streamingPort);

                // Αν είναι ενεργό το recording, ανοίγουμε και ffmpeg στον Client
                if (recordEnabled) {
                    appendLog("Starting recording...");

                    String outputFile = recorderManager.startRecording(
                            protocol,
                            recordingPort,
                            selectedVideo
                    );

                    appendLog("Recording file: " + outputFile);
                }

                // Μικρή καθυστέρηση για να προλάβουν να ανοίξουν ffplay / ffmpeg
                Thread.sleep(1000);

                String message = "PLAY;" + selectedVideo + ";" + protocol + ";" + streamingPort;

                if (recordEnabled) {
                    message = message + ";" + recordingPort;
                }

                output.println(message);

                appendLog("Sent to Server: " + message);

                String response = input.readLine();

                appendLog("Server response: " + response);

            } catch (Exception ex) {
                appendLog("Streaming error: " + ex.getMessage());
            }
        }).start();
    }

    private void stopStreaming() {
        try {
            playerManager.stopPlayer();
            recorderManager.stopRecording();

            closeConnection();

            appendLog("Streaming stopped.");
            appendLog("Connection closed.");

        } catch (Exception ex) {
            appendLog("Stop error: " + ex.getMessage());
        }
    }

    private void closeConnection() {
        try {
            if (output != null) {
                output.println("QUIT");
            }

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (Exception ex) {
            appendLog("Error while closing connection: " + ex.getMessage());
        }
    }

    private String[] getServerFromLoadBalancer() {
        try {
            Socket loadBalancerSocket = new Socket(LOAD_BALANCER_HOST, LOAD_BALANCER_PORT);

            BufferedReader lbInput = new BufferedReader(
                    new InputStreamReader(loadBalancerSocket.getInputStream())
            );

            PrintWriter lbOutput = new PrintWriter(
                    loadBalancerSocket.getOutputStream(),
                    true
            );

            lbOutput.println("GET_SERVER");

            String response = lbInput.readLine();

            loadBalancerSocket.close();

            if (response != null && response.startsWith("SERVER;")) {
                String[] parts = response.split(";");

                String host = parts[1];
                String port = parts[2];

                return new String[]{host, port};
            }

        } catch (Exception e) {
            appendLog("Load Balancer not available. Using default server.");
        }

        return new String[]{DEFAULT_SERVER_HOST, String.valueOf(DEFAULT_SERVER_PORT)};
    }

    private void openRecordingsFolder() {
    try {
        File recordingsFolder = new File("recordings");

        if (!recordingsFolder.exists()) {
            recordingsFolder.mkdirs();
            appendLog("Recordings folder created.");
        }

        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(recordingsFolder);
            appendLog("Opened recordings folder.");
        } else {
            appendLog("Opening folders is not supported on this system.");
        }

    } catch (Exception ex) {
        appendLog("Error opening recordings folder: " + ex.getMessage());
    }
}

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StreamingClientGUI gui = new StreamingClientGUI();
            gui.setVisible(true);
        });
    }
}