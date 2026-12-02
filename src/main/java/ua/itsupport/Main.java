package ua.itsupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.io.UserCsvLoader;
import ua.itsupport.model.ITTicket;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;
import ua.itsupport.model.WorkLog;
import ua.itsupport.repository.DuplicateIdentityException;
import ua.itsupport.repository.GenericRepository;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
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

        System.out.println("\n=== Лабораторна робота №4. Generics та Collections ===");
        GenericRepository<ITUser> usersRepo = new GenericRepository<>(
                "ITUsers",
                u -> u.toString().split(",")[0]
        );
        GenericRepository<Technician> techsRepo = new GenericRepository<>(
                "Technicians",
                t -> t.toString().split(",")[0]
        );
        GenericRepository<ITTicket> ticketsRepo = new GenericRepository<>(
                "Tickets",
                ITTicket::getTicketId
        );
        GenericRepository<WorkLog> workLogsRepo = new GenericRepository<>(
                "WorkLogs",
                wl -> wl.getTicket().getTicketId() + ":" + wl.getTechnician().hashCode() + ":" + wl.getLogDate()
        );

        ITUser u1 = ITUser.of("ivan@corp.ua", "Іван Петренко", "Engineering");
        ITUser u2 = ITUser.of("olena@corp.ua", "Олена Коваленко", "HR");
        usersRepo.add(u1);
        usersRepo.addAll(List.of(u2));

        Technician t1 = new Technician("TECH-01", "Олександр Мельник", 4);
        techsRepo.add(t1);

        LocalDate created = LocalDate.of(2026, 12, 1);
        ITTicket ticket1 = new ITTicket("TCK-101", u1, "HIGH", "Не працює VPN", created, null, "OPEN");
        ticketsRepo.add(ticket1);

        WorkLog log1 = WorkLog.of(ticket1, t1, LocalDate.of(2026, 12, 2), 2.5);
        workLogsRepo.add(log1);

        try {
            ticketsRepo.add(new ITTicket("TCK-101", u2, "LOW", "Дублікат заявки", created, null, "OPEN"));
        } catch (DuplicateIdentityException e) {
            System.out.println("Отримано виключення при дублікаті заявки: " + e.getMessage());
        }

        boolean inserted = ticketsRepo.addIfAbsent(ticket1);
        System.out.println("addIfAbsent для наявної заявки додав: " + inserted);

        System.out.println("Знайдено заявку TCK-101: " + ticketsRepo.findByIdentity("TCK-101").isPresent());
        System.out.println("Кількість записів у репозиторії WorkLogs: " + workLogsRepo.size());
        System.out.println("Видалено техніка: " + techsRepo.removeByIdentity(t1.toString().split(",")[0]));

        try {
            ticketsRepo.findAll().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Список findAll() захищено від змін, розмір Tickets: " + ticketsRepo.size());
        }

        try {
            ticketsRepo.add(null);
        } catch (IllegalArgumentException e) {
            System.out.println("Null відхилено: " + e.getMessage());
        }
    }
}