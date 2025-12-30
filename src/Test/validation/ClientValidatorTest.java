package Test.validation;

import Main.domain.Client;
import Main.exceptions.ValidationException;
import Main.validation.ClientValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientValidatorTest {
    private final ClientValidator validator = new ClientValidator();

    @Test
    void validClientTest() {
        Client validClient = new Client(1, "Alice", "alice@example.com", "123", true);
        assertDoesNotThrow(() -> validator.validate(validClient));
    }

    @Test
    void nullClientTest() {
        ValidationException validationException = assertThrows(ValidationException.class, () -> validator.validate(null));
        assertTrue(validationException.getMessage().toLowerCase().contains("null") || validationException.getMessage().toLowerCase().contains("client"));
    }

    @Test
    void emptyNameTest() {
        Client clientEmptyName = new Client(1, "  \t ", "alice@example.com", "123", true);
        ValidationException validationException = assertThrows(ValidationException.class, () -> validator.validate(clientEmptyName));
        assertTrue(validationException.getMessage().toLowerCase().contains("name"));
    }

    @Test
    void invalidEmailTest() {
        Client clientNoAtEmail = new Client(1, "A", "not-an-email", "123", true);
        Client clientNullEmail = new Client(1, "A", null, "123", true);
        assertThrows(ValidationException.class, () -> validator.validate(clientNoAtEmail));
        assertThrows(ValidationException.class, () -> validator.validate(clientNullEmail));
    }

    @Test
    void emptyPhoneTest() {
        Client clientEmptyPhone = new Client(1, "A", "a@b.com", " \t ", true);
        Client clientNullPhone = new Client(1, "A", "a@b.com", null, true);
        assertThrows(ValidationException.class, () -> validator.validate(clientEmptyPhone));
        assertThrows(ValidationException.class, () -> validator.validate(clientNullPhone));
    }
}
