package ua.itsupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.io.UserCsvLoader;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        UserCsvLoader loader = new UserCsvLoader();

        System.out.println("=== 1. Читання CSV-файлу з користувачами ===");
        Path validPath = Path.of("data", "users.csv");
        List<ITUser> users = loader.loadFromFile(validPath);
        System.out.println("Успішно завантажені користувачі (" + users.size() + "):");
        users.forEach(u -> System.out.println(" - " + u));
        System.out.println();

        System.out.println("=== 2. Спроба прочитати відсутній файл ===");
        Path missingPath = Path.of("data", "non_existent_file.csv");
        List<ITUser> emptyList = loader.loadFromFile(missingPath);
        System.out.println("Програма продовжила роботу. Завантажено записів: " + emptyList.size() + "\n");

        System.out.println("=== 3. Некоректне значення в сеттері змінюваного класу ===");
        Technician technician = new Technician("TECH-01", "Олександр Мельник", 4);
        try {
            System.out.println("Спроба встановити некоректний рівень навичок техніка...");
            technician.setSkillLevel(99);
        } catch (IllegalArgumentException e) {
            log.warn("Validation failed during technician update: {}", e.getMessage());
            System.out.println("Помилку перехоплено: " + e.getMessage() + "\n");
        }

        System.out.println("=== 4. Перевірка логування всіх трьох рівнів ===");
        log.info("Demonstration info log: application finished all scenarios");
        log.warn("Demonstration warning log: sample warning message");
        log.error("Demonstration error log: simulated non-fatal error state");
    }
}