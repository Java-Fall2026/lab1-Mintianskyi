package ua.itsupport.storage;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

public enum DataFormat {
    JSON,
    YAML;

    public static DataFormat fromPath(Path file) {
        Objects.requireNonNull(file, "Шлях до файлу не може бути null");
        String fileName = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (fileName.endsWith(".json")) {
            return JSON;
        }
        if (fileName.endsWith(".yaml") || fileName.endsWith(".yml")) {
            return YAML;
        }
        throw new IllegalArgumentException("Непідтримуване розширення файлу: " + file.getFileName());
    }
}