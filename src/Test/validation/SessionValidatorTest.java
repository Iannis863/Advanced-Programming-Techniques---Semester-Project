package Test.validation;

import Main.domain.Client;
import Main.domain.Session;
import Main.exceptions.ValidationException;
import Main.repository.ClientRepository;
import Main.repository.SessionRepository;
import Main.service.ClientService;
import Main.service.UndoService;
import Main.validation.ClientValidator;
import Main.validation.SessionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class SessionValidatorTest {
    private SessionValidator validator;

    @BeforeEach
    void setup() {
        ClientService clientService = new ClientService(new ClientRepository(), new SessionRepository(), new ClientValidator(), new UndoService());
        clientService.add(new Client(1, "Alice", "alice@example.com", "111", true));
        validator = new SessionValidator(clientService);
    }

    @Test
    void validSessionTest() {
        Session validSession = new Session(1, 1, LocalDateTime.of(2024, 1, 1, 10, 0), "Desc");
        assertDoesNotThrow(() -> validator.validate(validSession));
    }

    @Test
    void nullSessionTest() {
        ValidationException validationException = assertThrows(ValidationException.class, () -> validator.validate(null));
        assertTrue(validationException.getMessage().toLowerCase().contains("null") || validationException.getMessage().toLowerCase().contains("session"));
    }

    @Test
    void invalidClientIdTest() {
        Session sessionZeroId = new Session(1, 0, LocalDateTime.now(), "x");
        Session sessionNegativeId = new Session(1, -5, LocalDateTime.now(), "x");
        assertThrows(ValidationException.class, () -> validator.validate(sessionZeroId));
        assertThrows(ValidationException.class, () -> validator.validate(sessionNegativeId));
    }

    @Test
    void clientDoesNotExistTest() {
        Session sessionInvalidClientId = new Session(1, 999, LocalDateTime.now(), "x");
        ValidationException validationException = assertThrows(ValidationException.class, () -> validator.validate(sessionInvalidClientId));
        assertTrue(validationException.getMessage().toLowerCase().contains("does not exist"));
    }

    @Test
    void nullDateTimeTest() {
        Session sessionNullDate = new Session(1, 1, null, "x");
        ValidationException validationException = assertThrows(ValidationException.class, () -> validator.validate(sessionNullDate));
        assertTrue(validationException.getMessage().toLowerCase().contains("datetime"));
    }

    @Test
    void emptyDescriptionTest() {
        Session sessionEmptyDescription = new Session(1, 1, LocalDateTime.now(), "   \t ");
        Session sessionNullDescription = new Session(1, 1, LocalDateTime.now(), null);
        assertThrows(ValidationException.class, () -> validator.validate(sessionEmptyDescription));
        assertThrows(ValidationException.class, () -> validator.validate(sessionNullDescription));
    }
}
