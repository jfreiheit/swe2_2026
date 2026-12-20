package htw.freiheit.uebung.cor;

/**
 * Chain of Responsibility in reinem Java (Aufwärmübung aus Übung 8b).
 */
public abstract class SupportHandler {

    protected SupportHandler nextHandler;

    public void setNext(SupportHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    /** Entweder selbst lösen oder an das nächste Glied weitergeben. Gibt zurück, wer gelöst hat. */
    public String handleRequest(String problem, int schwierigkeitsgrad) {
        if (kannBearbeiten(schwierigkeitsgrad)) {
            return loeseProblem(problem);
        } else if (nextHandler != null) {
            System.out.println("-> Zu schwer für " + getClass().getSimpleName() + ", leite weiter...");
            return nextHandler.handleRequest(problem, schwierigkeitsgrad);
        }
        System.out.println("Keiner kann das Problem '" + problem + "' lösen.");
        return null;
    }

    protected abstract boolean kannBearbeiten(int schwierigkeitsgrad);

    protected abstract String loeseProblem(String problem);
}
