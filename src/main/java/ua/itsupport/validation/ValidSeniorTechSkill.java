package ua.itsupport.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SeniorTechSkillValidator.class)
public @interface ValidSeniorTechSkill {
    String message() default "Старший технік (код SR-) повинен мати рівень кваліфікації не нижче 4";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}