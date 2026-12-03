package ua.itsupport.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.itsupport.model.Technician;

public class SeniorTechSkillValidator implements ConstraintValidator<ValidSeniorTechSkill, Technician> {

    @Override
    public boolean isValid(Technician value, ConstraintValidatorContext context) {
        if (value == null || value.getTechCode() == null) {
            return true;
        }
        if (value.getTechCode().startsWith("SR-")) {
            return value.getSkillLevel() >= 4;
        }
        return true;
    }
}