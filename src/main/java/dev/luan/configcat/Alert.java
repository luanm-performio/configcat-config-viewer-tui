package dev.luan.configcat;

public record Alert(Level level, String message) {

    public enum Level {
        INFO,
        ERROR
    }

    public static Alert info(String message) {
        return new Alert(Level.INFO, message);
    }

    public static Alert error(String message) {
        return new Alert(Level.ERROR, message);
    }
}
