package htw.freiheit.uebung.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Der Nutzername darf kein reservierter Name sein (z.B. "admin"), egal in welcher Schreibweise.
 */
@Documented
@Constraint(validatedBy = KeinReservierterNameValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface KeinReservierterName {

    String message() default "Dieser Nutzername ist reserviert";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
