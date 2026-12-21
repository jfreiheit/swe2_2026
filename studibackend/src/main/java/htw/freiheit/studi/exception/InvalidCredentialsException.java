package htw.freiheit.studi.exception;

/**
 * Nutzername oder Passwort beim Login sind falsch. Die Meldung verrät bewusst nicht, welches von beiden.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Ungültige Zugangsdaten");
    }
}
