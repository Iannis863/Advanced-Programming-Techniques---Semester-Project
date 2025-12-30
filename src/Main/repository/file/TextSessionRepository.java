package Main.repository.file;

import Main.domain.Session;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TextSessionRepository extends TextFileRepository<Integer, Session> {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public TextSessionRepository(String filePath) { super(filePath); }

    @Override
    protected Session parseLine(String line) {
        String[] parts = line.split(",", 4);
        int id = Integer.parseInt(parts[0].trim());
        int clientId = Integer.parseInt(parts[1].trim());
        LocalDateTime dateTime = LocalDateTime.parse(parts[2].trim(), DATE_TIME_FORMATTER);
        String description = parts.length > 3 ? parts[3].trim() : "";
        return new Session(id, clientId, dateTime, description);
    }

    @Override
    protected String formatLine(Session session) {
        return session.getId() + "," + session.getClientId() + "," + DATE_TIME_FORMATTER.format(session.getDateTime()) + "," + session.getDescription();
    }
}
