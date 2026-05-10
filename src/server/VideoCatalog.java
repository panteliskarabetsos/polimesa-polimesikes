package server;

import common.VideoInfo;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class VideoCatalog {

    private String videosFolder;
    private List<VideoInfo> videos;

    public VideoCatalog(String videosFolder) {
        this.videosFolder = videosFolder;
        this.videos = new ArrayList<>();
    }

    public void scanVideos() {
        videos.clear();
        File folder = new File(videosFolder);
        File[] files = folder.listFiles();

        if (files == null) {
            System.out.println("Δεν βρέθηκε ο φάκελος videos.");
            return;
        }

        for (File file : files) {
            if (file.isFile()) {
                VideoInfo video = parseVideoFile(file);
                if (video != null) {
                    videos.add(video);
                }
            }
        }
    }

    private VideoInfo parseVideoFile(File file) {
        String fileName = file.getName();
        if (!(fileName.endsWith(".mp4") || fileName.endsWith(".mkv") || fileName.endsWith(".avi"))) {
            return null;
        }
        int dashIndex = fileName.lastIndexOf("-");
        int dotIndex = fileName.lastIndexOf(".");

        if (dashIndex == -1 || dotIndex == -1) {
            return null;
        }

        String movieName = fileName.substring(0, dashIndex);
        String resolution = fileName.substring(dashIndex + 1, dotIndex);
        String format = fileName.substring(dotIndex + 1);

        return new VideoInfo(
                movieName,
                resolution,
                format,
                fileName,
                file.getAbsolutePath()
        );
    }

    public List<VideoInfo> getVideos() {
        return videos;
    }

    public List<VideoInfo> getVideosForClient(double bandwidthMbps, String selectedFormat) {
        List<VideoInfo> result = new ArrayList<>();
        for (VideoInfo video : videos) {
            double requiredMbps = getRequiredMbps(video.getResolution());
            boolean sameFormat = video.getFormat().equalsIgnoreCase(selectedFormat);
            boolean bandwidthOk = requiredMbps <= bandwidthMbps;

            if (sameFormat && bandwidthOk) {
                result.add(video);
            }
        }
        return result;
    }

    private double getRequiredMbps(String resolution) {
        switch (resolution) {
            case "240p":
                return 0.7;
            case "360p":
                return 1.0;
            case "480p":
                return 2.0;
            case "720p":
                return 5.0;
            case "1080p":
                return 8.0;
            default:
                return 999.0;
        }
    }

    public VideoInfo findVideoByFileName(String fileName) {
        for (VideoInfo video : videos) {
            if (video.getFileName().equals(fileName)) {
                return video;
            }
        }
        return null;
    }
}