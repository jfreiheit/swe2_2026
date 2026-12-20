package htw.freiheit.uebung.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Locale;
import java.util.Set;

public class KeinReservierterNameValidator implements ConstraintValidator<KeinReservierterName, String> {

    private static final Set<String> RESERVIERT = Set.of("admin", "root", "system", "support");

    @Override
    public boolean isValid(String name, ConstraintValidatorContext context) {
        // null gilt als gültig: Ob ein Wert vorhanden sein muss, prüft @NotBlank
        return name == null || !RESERVIERT.contains(name.toLowerCase(Locale.ROOT));
    }
}
