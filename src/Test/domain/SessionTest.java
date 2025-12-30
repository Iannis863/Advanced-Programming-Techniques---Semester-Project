package Test.domain;

import Main.domain.Session;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class SessionTest {

    @Test
    void constructorAndGettersTest() {
        LocalDateTime dateTime = LocalDateTime.of(2024, 1, 1, 0, 0);
        Session session = new Session(1, 1, dateTime, "Desc");
        assertEquals(1, session.getId());
        assertEquals(1, session.getClientId());
        assertEquals(dateTime, session.getDateTime());
        assertEquals("Desc", session.getDescription());
    }

    @Test
    void settersTest() {
        Session session = new Session(2, 2, LocalDateTime.now(), "Desc2");
        session.setClientId(3);
        session.setDateTime(LocalDateTime.of(2024, 1, 11, 10, 0));
        session.setDescription("Desc3");
        assertEquals(3, session.getClientId());
        assertEquals(LocalDateTime.of(2024, 1, 11, 10, 0), session.getDateTime());
        assertEquals("Desc3", session.getDescription());
    }

    @Test
    void equalsTest() {
        Session session = new Session(5, 1, LocalDateTime.of(2025,10, 10, 0,0), "D1");
        Session sessionCopy = new Session(5, 1, LocalDateTime.of(2025,10,10,0,0), "D1");
        Session differentSession = new Session(6, 2, LocalDateTime.now(), "D2");
        assertEquals(session, sessionCopy);
        assertNotEquals(session, differentSession);
        assertNotEquals(null, session);
        assertNotEquals(new Object(), session);
    }

    @Test
    void toStringTest() {
        Session session = new Session(7, 3, LocalDateTime.of(2024, 2, 20, 14, 30), "Therapy");
        String sessionAsString = session.toString();
        assertTrue(sessionAsString.contains("id=7"));
        assertTrue(sessionAsString.contains("clientId=3"));
        assertTrue(sessionAsString.contains("2024-02-20T14:30"));
        assertTrue(sessionAsString.contains("Therapy"));
    }
}
