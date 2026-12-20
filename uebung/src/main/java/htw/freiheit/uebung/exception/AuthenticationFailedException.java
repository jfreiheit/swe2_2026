package htw.freiheit.uebung.exception;

/**
 * Benutzername oder Passwort sind falsch. Die Meldung verrät bewusst nicht, welches von beiden.
 */
public class AuthenticationFailedException extends RuntimeException {

    public AuthenticationFailedException() {
        super("Benutzername oder Passwort falsch");
    }
}
