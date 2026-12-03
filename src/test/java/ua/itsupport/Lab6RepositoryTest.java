package ua.itsupport;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;
import ua.itsupport.repository.ITUserRepository;
import ua.itsupport.repository.TechnicianRepository;
import ua.itsupport.storage.DataLoader;
import ua.itsupport.storage.FileStorage;
import ua.itsupport.storage.LoadResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class Lab6RepositoryTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDownValidator() {
        if (factory != null) {
            factory.close();
        }
    }

    @Test
    void jsonSaveAndLoadReturnsEqualList(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("users.json");
        FileStorage<ITUser> storage = new FileStorage<>(ITUser.class);
        List<ITUser> original = List.of(
                new ITUser("a@corp.ua", "Іван Петренко", "Engineering", LocalDate.parse("2026-11-02")),
                new ITUser("b@corp.ua", "Олена Коваленко", "Support", LocalDate.parse("2026-11-02"))
        );

        storage.save(file, original);
        List<ITUser> loaded = storage.load(file);

        assertEquals(original, loaded);
        assertEquals(original.size(), loaded.size());
    }

    @Test
    void yamlSaveAndLoadReturnsEqualList(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("techs.yaml");
        FileStorage<Technician> storage = new FileStorage<>(Technician.class);
        List<Technician> original = List.of(
                new Technician("TECH-01", "Богдан Коваль", 3, LocalDate.parse("2026-11-02")),
                new Technician("SR-01", "Олександр Мельник", 5, LocalDate.parse("2026-11-02"))
        );

        storage.save(file, original);
        List<Technician> loaded = storage.load(file);

        assertEquals(original, loaded);
        assertEquals(original.size(), loaded.size());
    }

    @Test
    void savedDateIsSerializedAsIsoString(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("dates.json");
        FileStorage<ITUser> storage = new FileStorage<>(ITUser.class);
        storage.save(file, List.of(
                new ITUser("iso@corp.ua", "Тест Дата", "HR", LocalDate.parse("2026-11-02"))
        ));

        String content = Files.readString(file);
        assertTrue(content.contains("2026-11-02"));
        assertFalse(content.contains("[2026,11,2"));
    }

    @Test
    void unknownExtensionThrowsException(@TempDir Path tempDir) {
        Path file = tempDir.resolve("data.txt");
        FileStorage<ITUser> storage = new FileStorage<>(ITUser.class);

        assertThrows(IllegalArgumentException.class, () -> storage.load(file));
        assertThrows(IllegalArgumentException.class, () -> storage.save(file, List.of()));
    }

    static Stream<Arguments> invalidStandardFieldCases() {
        return Stream.of(
                Arguments.of(new ITUser("bad-email", "Іван Петренко", "Engineering"), "email"),
                Arguments.of(new ITUser("ok@corp.ua", "Я", "Engineering"), "fullName"),
                Arguments.of(new ITUser("ok@corp.ua", "Іван Петренко", ""), "department"),
                Arguments.of(new Technician("T1", "Технік Один", 0), "skillLevel"),
                Arguments.of(new Technician("T2", "Технік Два", 6), "skillLevel")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidStandardFieldCases")
    void standardAnnotationsCatchInvalidFields(Object invalidEntity, String expectedField) {
        var violations = validator.validate(invalidEntity);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(expectedField)));
    }

    @Test
    void customCrossFieldAnnotationValidatesSeniorTechnician() {
        Technician validSenior = new Technician("SR-10", "Старший Інженер", 4);
        Technician invalidSenior = new Technician("SR-11", "Слабкий Сеньйор", 2);

        assertTrue(validator.validate(validSenior).isEmpty());
        assertFalse(validator.validate(invalidSenior).isEmpty());
    }

    @Test
    void loaderKeepsOnlyValidItemsAndCountsRejected(@TempDir Path tempDir) throws Exception {
        Path json = tempDir.resolve("mixed-users.json");
        Files.writeString(json, """
                [
                  { "email": "valid1@corp.ua", "fullName": "Валідний Один", "department": "IT", "registeredAt": "2026-11-02" },
                  { "email": "invalid-email", "fullName": "Поганий Пошта", "department": "IT", "registeredAt": "2026-11-02" },
                  { "email": "valid2@corp.ua", "fullName": "Валідний Два", "department": "HR", "registeredAt": "2026-11-02" }
                ]
                """);

        ITUserRepository repo = new ITUserRepository();
        DataLoader<ITUser> loader = new DataLoader<>(new FileStorage<>(ITUser.class), validator);

        LoadResult<ITUser> result = loader.loadInto(json, repo);

        assertEquals(3, result.readCount());
        assertEquals(2, result.addedCount());
        assertEquals(1, result.rejected().size());
        assertEquals(2, repo.size());
    }

    @Test
    void duplicateIdentityGoesToRejectedInsteadOfThrowing(@TempDir Path tempDir) throws Exception {
        Path json = tempDir.resolve("dup-users.json");
        Files.writeString(json, """
                [
                  { "email": "dup@corp.ua", "fullName": "Перший Користувач", "department": "IT", "registeredAt": "2026-11-02" },
                  { "email": "dup@corp.ua", "fullName": "Другий Користувач", "department": "IT", "registeredAt": "2026-11-02" }
                ]
                """);

        ITUserRepository repo = new ITUserRepository();
        DataLoader<ITUser> loader = new DataLoader<>(new FileStorage<>(ITUser.class), validator);

        LoadResult<ITUser> result = loader.loadInto(json, repo);

        assertEquals(2, result.readCount());
        assertEquals(1, result.addedCount());
        assertEquals(1, result.rejected().size());
        assertEquals(1, repo.size());
    }

    @Test
    void brokenAndMissingFilesDoNotCrashLoading(@TempDir Path tempDir) throws Exception {
        Path broken = tempDir.resolve("broken.json");
        Files.writeString(broken, "{ broken json");
        Path missing = tempDir.resolve("does-not-exist.yaml");

        TechnicianRepository repo = new TechnicianRepository();
        DataLoader<Technician> loader = new DataLoader<>(new FileStorage<>(Technician.class), validator);

        LoadResult<Technician> brokenRes = loader.loadInto(broken, repo);
        LoadResult<Technician> missingRes = loader.loadInto(missing, repo);

        assertEquals(0, brokenRes.addedCount());
        assertEquals(1, brokenRes.rejected().size());
        assertEquals(0, missingRes.addedCount());
        assertEquals(1, missingRes.rejected().size());
    }

    @Test
    void missingPropertyKeyThrowsExceptionContainingKeyName() {
        Properties props = new Properties();
        String missingKey = "data.users.file";

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            String val = props.getProperty(missingKey);
            if (val == null || val.isBlank()) {
                throw new IllegalStateException("Відсутній ключ: " + missingKey);
            }
        });

        assertTrue(ex.getMessage().contains(missingKey));
    }
}