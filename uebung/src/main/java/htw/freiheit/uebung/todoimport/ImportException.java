package htw.freiheit.uebung.todoimport;

/** Eine Zeile kann nicht importiert werden. Die Meldung landet in ImportResultDTO.errors. */
public class ImportException extends RuntimeException {

    public ImportException(String message) {
        super(message);
    }
}
