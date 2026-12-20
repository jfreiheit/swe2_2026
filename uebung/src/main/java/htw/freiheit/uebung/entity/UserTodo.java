package htw.freiheit.uebung.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Verknüpfungstabelle der m:n-Relation zwischen User und Todo (Zuweisung eines Todos an einen Nutzer).
 */
@Entity
@Table(name = "user_todos", uniqueConstraints =
        @UniqueConstraint(columnNames = {"user_id", "todo_id"}))
public class UserTodo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "todo_id", nullable = false)
    private Todo todo;

    public UserTodo() {
    }

    public UserTodo(User user, Todo todo) {
        this.user = user;
        this.todo = todo;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Todo getTodo() {
        return todo;
    }
}
