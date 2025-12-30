package Test.filter.client;

import Main.domain.Client;
import Main.filter.client.ClientEmailDomainFilter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientEmailDomainFilterTest {

    @Test
    void nullDomainTest() {
        ClientEmailDomainFilter emailDomainFilter = new ClientEmailDomainFilter(null);
        assertFalse(emailDomainFilter.test(new Client(1, "Alice", "alice@example.com", "1", true)));
    }

    @Test
    void caseInsensitiveDomainTest() {
        ClientEmailDomainFilter emailDomainFilter = new ClientEmailDomainFilter("EXAMPLE.COM");
        assertTrue(emailDomainFilter.test(new Client(1, "Alice", "alice@example.com", "1", true)));
        assertFalse(emailDomainFilter.test(new Client(2, "Bob", "bob@other.com", "2", true)));
    }

    @Test
    void invalidEmailOrNullEmailTest() {
        ClientEmailDomainFilter emailDomainFilter = new ClientEmailDomainFilter("example.com");
        assertFalse(emailDomainFilter.test(new Client(1, "A", null, "1", true))); // null email
        assertFalse(emailDomainFilter.test(new Client(2, "B", "no-at-symbol", "2", true))); // missing '@'
        assertFalse(emailDomainFilter.test(new Client(3, "C", "trailing@", "3", true))); // trailing '@'
    }
}
