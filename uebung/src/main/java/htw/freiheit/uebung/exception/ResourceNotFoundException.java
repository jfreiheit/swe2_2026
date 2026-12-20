package htw.freiheit.uebung.exception;

/**
 * Eine angefragte Ressource (z.B. ein Nutzer) existiert nicht.
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String resource;
    private final Long id;

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " nicht gefunden: " + id);
        this.resource = resource;
        this.id = id;
    }

    /** Für Ressourcen ohne eigene ID, z.B. eine Zuweisung, die durch zwei IDs bestimmt ist. */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resource = null;
        this.id = null;
    }

    public String getResource() {
        return resource;
    }

    public Long getId() {
        return id;
    }
}
