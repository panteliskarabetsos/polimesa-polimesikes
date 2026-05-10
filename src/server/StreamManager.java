package server;

import common.VideoInfo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StreamManager {

    public Process startStream(VideoInfo video, String protocol, String clientIp, int clientPort) throws IOException {
        if (protocol.equalsIgnoreCase("UDP")) {
            return startUdpStream(video, clientIp, clientPort);
        } else if (protocol.equalsIgnoreCase("TCP")) {
            return startTcpStream(video, clientIp, clientPort);
        } else if (protocol.equalsIgnoreCase("RTP/UDP")) {
            return startRtpUdpStream(video, clientIp, clientPort);
        } else {
            throw new IllegalArgumentException("Unsupported protocol: " + protocol);
        }
    }

    private Process startUdpStream(VideoInfo video, String clientIp, int clientPort) throws IOException {
        List<String> command = new ArrayList<>();
        command.add("ffmpeg");
        command.add("-re");
        command.add("-i");
        command.add(video.getFilePath());
        command.add("-f");
        command.add("mpegts");
        command.add("udp://" + clientIp + ":" + clientPort + "?pkt_size=1316");
        System.out.println("Starting FFmpeg UDP stream:");
        System.out.println(String.join(" ", command));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.inheritIO();
        return builder.start();
    }

    private Process startTcpStream(VideoInfo video, String clientIp, int clientPort) throws IOException {
        List<String> command = new ArrayList<>();
        command.add("ffmpeg");
        command.add("-re");
        command.add("-i");
        command.add(video.getFilePath());
        command.add("-f");
        command.add("mpegts");
        command.add("tcp://" + clientIp + ":" + clientPort);
        System.out.println("Starting FFmpeg TCP stream:");
        System.out.println(String.join(" ", command));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.inheritIO();
        return builder.start();
    }

    private Process startRtpUdpStream(VideoInfo video, String clientIp, int clientPort) throws IOException {
        List<String> command = new ArrayList<>();
        command.add("ffmpeg");
        command.add("-re");
        command.add("-i");
        command.add(video.getFilePath());
        command.add("-f");
        command.add("rtp_mpegts");
        command.add("rtp://" + clientIp + ":" + clientPort);

        System.out.println("Starting FFmpeg RTP/UDP stream:");
        System.out.println(String.join(" ", command));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.inheritIO();

        return builder.start();
    }

    public void stopStream(Process streamProcess) {
        if (streamProcess != null && streamProcess.isAlive()) {
            streamProcess.destroy();
            System.out.println("FFmpeg stream stopped.");
        }
    }
}