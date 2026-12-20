package htw.freiheit.uebung.reminder;

import java.util.List;

/**
 * Rolle „kann Antworten lesen“ (ISP).
 */
public interface ReplyReader {

    List<String> readReplies(String recipient);
}
