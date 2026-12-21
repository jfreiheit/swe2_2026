package htw.freiheit.uebung.todoimport;

import java.util.List;

/** Ergebnis eines Imports: wie viele Todos angelegt wurden und warum die übrigen Zeilen nicht. */
public record ImportResultDTO(int imported, List<String> errors) {
}
