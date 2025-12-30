package Test.filter.session;

import Main.domain.Session;
import Main.filter.session.SessionByClientIdFilter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class SessionByClientIdFilterTest {

    @Test
    void nullClientIdOnItemTest() {
        SessionByClientIdFilter clientIdFilter = new SessionByClientIdFilter(1);
        Session session = new Session(1, null, LocalDateTime.now(), "d");
        assertFalse(clientIdFilter.test(session));
    }

    @Test
    void matchAndNoMatchTest() {
        SessionByClientIdFilter clientIdFilter = new SessionByClientIdFilter(2);
        assertTrue(clientIdFilter.test(new Session(1, 2, LocalDateTime.now(), "d")));
        assertFalse(clientIdFilter.test(new Session(2, 3, LocalDateTime.now(), "d")));
    }
}
