package Main.domain;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class Session implements Identifiable<Integer>, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Integer id;
    private Integer clientId;
    private LocalDateTime dateTime;
    private String description;

    public Session(Integer id, Integer clientId, LocalDateTime dateTime, String description) {
        this.id = id;
        this.clientId = clientId;
        this.dateTime = dateTime;
        this.description = description;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Session session = (Session) other;
        return id.equals(session.id) && clientId.equals(session.clientId) && dateTime.equals(session.dateTime) && description.equals(session.description);
    }

    @Override
    public String toString() {
        return "Session{" +
                "id=" + id +
                ", clientId=" + clientId +
                ", dateTime=" + dateTime +
                ", description='" + description + '\'' +
                '}';
    }
}
