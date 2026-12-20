package htw.freiheit.uebung.cor;

import java.util.ArrayList;
import java.util.List;

/**
 * Glied, das jedes Ticket protokolliert und es immer weitergibt, wie ein Filter in Spring Security.
 */
public class TicketLogger extends SupportHandler {

    private final List<String> protokoll = new ArrayList<>();

    @Override
    public String handleRequest(String problem, int schwierigkeitsgrad) {
        protokoll.add(problem + " (Grad " + schwierigkeitsgrad + ")");
        return nextHandler != null ? nextHandler.handleRequest(problem, schwierigkeitsgrad) : null;
    }

    @Override
    protected boolean kannBearbeiten(int schwierigkeitsgrad) {
        return false;
    }

    @Override
    protected String loeseProblem(String problem) {
        return null;
    }

    public List<String> getProtokoll() {
        return protokoll;
    }
}
