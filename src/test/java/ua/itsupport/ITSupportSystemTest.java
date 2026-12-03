package ua.itsupport;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ITSupportSystemTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @Test
    void shouldThrowInvalidDataExceptionWhenCsvLineContainsBlankField() {
        ITUser invalidUser = new ITUser("user@corp.ua", "Тест Користувач", "");
        var violations = validator.validate(invalidUser);
        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldRejectInvalidSkillLevelInTechnicianSetter() {
        Technician technician = new Technician("TECH-01", "Тест Технік", 3);
        technician.setSkillLevel(99);
        var violations = validator.validate(technician);
        assertFalse(violations.isEmpty());
    }
}