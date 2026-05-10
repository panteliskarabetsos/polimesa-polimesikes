package server;

import common.VideoInfo;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class VideoConverter {

    private static final int[] RESOLUTIONS = {240, 360, 480, 720, 1080};
    private static final String[] FORMATS = {"mp4", "mkv", "avi"};

    public void createMissingResolutions(VideoCatalog catalog) {
        System.out.println("Έλεγχος για ελλείπουσες αναλύσεις και formats...");
        Map<String, VideoInfo> bestVideoPerMovie = new HashMap<>();

        for (VideoInfo video : catalog.getVideos()) {
            String movieName = video.getMovieName();
            if (!bestVideoPerMovie.containsKey(movieName)) {
                bestVideoPerMovie.put(movieName, video);
            } else {
                VideoInfo currentBest = bestVideoPerMovie.get(movieName);
                int currentBestResolution = getResolutionNumber(currentBest.getResolution());
                int videoResolution = getResolutionNumber(video.getResolution());
                if (videoResolution > currentBestResolution) {
                    bestVideoPerMovie.put(movieName, video);
                }
            }
        }

        for (VideoInfo sourceVideo : bestVideoPerMovie.values()) {
            createMissingVersions(sourceVideo);
        }
        System.out.println("Ο έλεγχος αναλύσεων και formats ολοκληρώθηκε.");
    }

    private void createMissingVersions(VideoInfo sourceVideo) {
        int sourceResolution = getResolutionNumber(sourceVideo.getResolution());
        File sourceFile = new File(sourceVideo.getFilePath());
        File videosFolder = sourceFile.getParentFile();
        for (String targetFormat : FORMATS) {
            for (int targetResolution : RESOLUTIONS) {
                if (targetResolution > sourceResolution) {
                    continue;
                }
                String newFileName = sourceVideo.getMovieName()
                        + "-"
                        + targetResolution
                        + "p."
                        + targetFormat;

                File newFile = new File(videosFolder, newFileName);
                if (newFile.exists()) {
                    System.out.println("Υπάρχει ήδη: " + newFileName);
                    continue;
                }
                convertVideo(sourceFile, newFile, targetResolution, targetFormat);
            }
        }
    }

    private void convertVideo(File inputFile, File outputFile, int targetResolution, String targetFormat) {
        try {
            System.out.println("Δημιουργία αρχείου: " + outputFile.getName());
            ProcessBuilder builder;
            if (targetFormat.equalsIgnoreCase("avi")) {
                builder = new ProcessBuilder(
                        "ffmpeg",
                        "-y",
                        "-i", inputFile.getAbsolutePath(),
                        "-vf", "scale=-2:" + targetResolution,
                        "-c:v", "mpeg4",
                        "-c:a", "mp3",
                        outputFile.getAbsolutePath()
                );
            } else {
                builder = new ProcessBuilder(
                        "ffmpeg",
                        "-y",
                        "-i", inputFile.getAbsolutePath(),
                        "-vf", "scale=-2:" + targetResolution,
                        "-c:v", "libx264",
                        "-preset", "veryfast",
                        "-c:a", "aac",
                        outputFile.getAbsolutePath()
                );
            }
            builder.inheritIO();
            Process process = builder.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Ολοκληρώθηκε: " + outputFile.getName());
            } else {
                System.out.println("Απέτυχε η δημιουργία: " + outputFile.getName());
            }

        } catch (Exception e) {
            System.out.println("Σφάλμα κατά τη μετατροπή του video:");
            e.printStackTrace();
        }
    }

    private int getResolutionNumber(String resolution) {
        try {
            return Integer.parseInt(resolution.replace("p", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}