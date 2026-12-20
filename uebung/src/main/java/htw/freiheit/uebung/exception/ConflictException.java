package htw.freiheit.uebung.exception;

/**
 * Die Anfrage widerspricht den vorhandenen Daten, z.B. weil ein Nutzername bereits vergeben ist.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
