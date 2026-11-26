package ua.itsupport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.itsupport.exception.InvalidDataException;
import ua.itsupport.io.UserCsvLoader;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ITSupportSystemTest {

    private final UserCsvLoader loader = new UserCsvLoader();

    @Test
    @DisplayName("Should successfully create ITUser via factory method")
    void shouldCreateValidUser() {
        ITUser user = ITUser.of("ivan.petrenko@corp.ua", "Іван Петренко", "Engineering");
        assertNotNull(user);
    }

    @Test
    @DisplayName("Should parse valid CSV line into ITUser")
    void shouldParseValidCsvLine() throws InvalidDataException {
        ITUser user = loader.parseLine("olena.koval@corp.ua,Олена Коваленко,HR", 2);
        assertNotNull(user);
    }

    @Test
    @DisplayName("Should throw InvalidDataException when CSV line has missing columns")
    void shouldThrowExceptionOnMissingColumns() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> loader.parseLine("ivan.petrenko@corp.ua,Іван Петренко", 4)
        );
        assertTrue(exception.getMessage().contains("line 4"));
        assertInstanceOf(IndexOutOfBoundsException.class, exception.getCause());
    }

    @Test
    @DisplayName("Should throw InvalidDataException when CSV line contains blank field")
    void shouldThrowExceptionOnBlankFieldInCsv() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> loader.parseLine("   ,Іван Петренко,IT", 5)
        );
        assertTrue(exception.getMessage().contains("line 5"));
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
    }

    @Test
    @DisplayName("Should skip invalid rows and load valid users from temporary CSV")
    void shouldLoadValidUsersFromTempCsv(@TempDir Path tempDir) throws Exception {
        Path tempCsv = tempDir.resolve("test_users.csv");
        String csvContent = String.join("\n",
                "email,fullName,department",
                "valid1@corp.ua,Valid One,IT",
                "broken_row",
                "valid2@corp.ua,Valid Two,QA"
        );
        Files.writeString(tempCsv, csvContent);

        List<ITUser> users = loader.loadFromFile(tempCsv);
        assertEquals(2, users.size());
    }

    @Test
    @DisplayName("Should return empty list when CSV file does not exist")
    void shouldReturnEmptyListForMissingFile(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("missing.csv");
        List<ITUser> users = loader.loadFromFile(missing);
        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    @Test
    @DisplayName("Should reject invalid skill level in Technician setter")
    void shouldThrowExceptionOnInvalidSkillLevelInSetter() {
        Technician tech = new Technician("TECH-1", "Олександр Мельник", 3);
        assertThrows(IllegalArgumentException.class, () -> tech.setSkillLevel(10));
    }
}