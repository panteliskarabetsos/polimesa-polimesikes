package common;

public class VideoInfo {
    private String movieName;
    private String resolution;
    private String format;
    private String fileName;
    private String filePath;

    public VideoInfo(String movieName, String resolution, String format, String fileName, String filePath) {
        this.movieName = movieName;
        this.resolution = resolution;
        this.format = format;
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public String getMovieName() {
        return movieName;
    }

    public String getResolution() {
        return resolution;
    }

    public String getFormat() {
        return format;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    @Override
    public String toString() {
        return fileName;
    }
}