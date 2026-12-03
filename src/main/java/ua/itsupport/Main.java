package ua.itsupport;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;
import ua.itsupport.repository.ITUserRepository;
import ua.itsupport.repository.SortOrder;
import ua.itsupport.repository.TechnicianRepository;
import ua.itsupport.storage.DataLoader;
import ua.itsupport.storage.FileStorage;
import ua.itsupport.storage.LoadResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Properties props = loadProperties("app.properties");
        Path usersFile = Path.of(requireProperty(props, "data.users.file"));
        Path techniciansFile = Path.of(requireProperty(props, "data.technicians.file"));
        Path brokenFile = Path.of(requireProperty(props, "data.broken.file"));
        Path exportedUsersFile = Path.of(requireProperty(props, "data.exported.users.file"));
        log.info("Конфігурацію завантажено: users='{}', technicians='{}', broken='{}'",
                usersFile, techniciansFile, brokenFile);

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            FileStorage<ITUser> userStorage = new FileStorage<>(ITUser.class);
            FileStorage<Technician> technicianStorage = new FileStorage<>(Technician.class);

            DataLoader<ITUser> userLoader = new DataLoader<>(userStorage, validator);
            DataLoader<Technician> technicianLoader = new DataLoader<>(technicianStorage, validator);

            ITUserRepository userRepo = new ITUserRepository();
            TechnicianRepository technicianRepo = new TechnicianRepository();

            LoadResult<ITUser> usersResult = userLoader.loadInto(usersFile, userRepo);
            printLoadSummary("users.json", usersResult);

            LoadResult<Technician> techResult = technicianLoader.loadInto(techniciansFile, technicianRepo);
            printLoadSummary("technicians.yaml", techResult);

            LoadResult<ITUser> brokenResult = userLoader.loadInto(brokenFile, userRepo);
            printLoadSummary("broken.json", brokenResult);

            userRepo.add(new ITUser("new.admin@corp.ua", "Новий Адміністратор", "Engineering"));
            userRepo.removeByIdentity("anna@corp.ua");

            List<ITUser> updatedUsers = userRepo.findAllSortedByIdentity(SortOrder.ASC);
            if (exportedUsersFile.getParent() != null) {
                Files.createDirectories(exportedUsersFile.getParent());
            }
            userStorage.save(exportedUsersFile, updatedUsers);
            log.info("Збережено {} користувачів у '{}'", updatedUsers.size(), exportedUsersFile);

            List<ITUser> reloadedUsers = userStorage.load(exportedUsersFile);
            boolean matches = updatedUsers.equals(reloadedUsers) && updatedUsers.size() == reloadedUsers.size();
            log.info("Повторне завантаження '{}': записів={}, вміст збігається={}",
                    exportedUsersFile, reloadedUsers.size(), matches);
            System.out.println("Повторне завантаження збігається: " + matches + " (кількість: " + reloadedUsers.size() + ")");

        } catch (IOException ex) {
            log.error("Помилка вводу-виводу під час роботи програми: {}", ex.getMessage(), ex);
        }
    }

    private static Properties loadProperties(String resourceName) {
        Properties props = new Properties();
        try (InputStream in = Main.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IllegalStateException("Не знайдено файл конфігурації у classpath: " + resourceName);
            }
            props.load(in);
            return props;
        } catch (IOException ex) {
            throw new IllegalStateException("Не вдалося прочитати " + resourceName + ": " + ex.getMessage(), ex);
        }
    }

    private static String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Відсутній або порожній обов'язковий ключ у конфігурації: " + key);
        }
        return value.trim();
    }

    private static <T> void printLoadSummary(String sourceName, LoadResult<T> result) {
        System.out.printf("Файл [%s]: прочитано=%d, додано=%d, відкинуто=%d%n",
                sourceName, result.readCount(), result.addedCount(), result.rejected().size());
        result.rejected().forEach(r -> System.out.printf(
                "  -> запис #%d | поле: %s | причина: %s%n",
                r.recordNumber(), r.field(), r.message()
        ));
    }
}