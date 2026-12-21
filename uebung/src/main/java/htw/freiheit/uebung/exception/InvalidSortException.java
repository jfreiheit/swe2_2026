package htw.freiheit.uebung.exception;

import java.util.Collection;

/** Ein Client möchte nach einem Feld sortieren, das dafür nicht freigegeben ist. */
public class InvalidSortException extends RuntimeException {

    public InvalidSortException(String property, Collection<String> allowed) {
        super("Nach " + property + " kann nicht sortiert werden. Erlaubt: " + String.join(", ", allowed));
    }
}
