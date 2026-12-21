package htw.freiheit.uebung.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;

@Entity
@Table(name = "todos")
public class Todo {

    /** Regeln für den Titel, an einer Stelle (DRY): gelten für die API und für den CSV-Import. */
    public static final int TITLE_MIN_LENGTH = 3;
    public static final int TITLE_MAX_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    // 1:n: Ein Nutzer legt viele Todos an. Der Fremdschlüssel creator_id steht auf der n-Seite (todos).
    @ManyToOne(optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    private String description;

    private LocalDate dueDate;

    // @ColumnDefault: Bereits vorhandene Zeilen bekommen beim Hinzufügen der Spalte einen Wert
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @ColumnDefault("'MEDIUM'")
    private Priority priority;

    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean done;

    /** Für JPA. Im eigenen Code wird ein Todo nur über den Builder erzeugt. */
    protected Todo() {
    }

    private Todo(Builder builder) {
        this.title = builder.title;
        this.creator = builder.creator;
        this.description = builder.description;
        this.dueDate = builder.dueDate;
        this.priority = builder.priority;
        this.done = builder.done;
    }

    /** Einstieg in den Builder: die Pflichtfelder gleich hier, die optionalen danach. */
    public static Builder builder(String title, User creator) {
        return new Builder(title, creator);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public User getCreator() {
        return creator;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public boolean isDone() {
        return done;
    }

    /** Die eine maßgebliche Regel für „überfällig“ (DRY): offen und Fälligkeit vor dem angegebenen Tag. */
    public boolean isOverdue(LocalDate today) {
        return !done && dueDate != null && dueDate.isBefore(today);
    }

    /** Überfällig und der Ersteller bekommt Erinnerungen. Spricht nur mit dem direkten Nachbarn creator (LoD). */
    public boolean needsReminder(LocalDate today) {
        return isOverdue(today) && creator.receivesReminders();
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public static final class Builder {

        private final String title;
        private final User creator;
        private String description;
        private LocalDate dueDate;
        private Priority priority = Priority.MEDIUM;
        private boolean done;

        private Builder(String title, User creator) {
            this.title = title;
            this.creator = creator;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder dueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public Builder done(boolean done) {
            this.done = done;
            return this;
        }

        /** Prüft die Regeln, die für jedes Todo gelten, und erzeugt es. */
        public Todo build() {
            if (title == null || title.isBlank()) {
                throw new IllegalStateException("Ein Todo braucht einen Titel");
            }
            if (creator == null) {
                throw new IllegalStateException("Ein Todo braucht einen Ersteller");
            }
            if (priority == null) {
                throw new IllegalStateException("Ein Todo braucht eine Priorität");
            }
            return new Todo(this);
        }
    }
}
