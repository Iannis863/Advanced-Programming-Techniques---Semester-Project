package Test.filter.client;

import Main.domain.Client;
import Main.filter.client.ClientNameContainsFilter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientNameContainsFilterTest {

    @Test
    void nullFragmentTest() {
        ClientNameContainsFilter clientNameContainsFilter = new ClientNameContainsFilter(null);
        assertTrue(clientNameContainsFilter.test(new Client(1, "Alice", "a@a.com", "1", true)));
    }

    @Test
    void caseInsensitiveTest() {
        ClientNameContainsFilter clientNameContainsFilter = new ClientNameContainsFilter("li");
        assertTrue(clientNameContainsFilter.test(new Client(1, "ALIce", "a@a.com", "1", true)));
        assertFalse(clientNameContainsFilter.test(new Client(2, "Bob", "b@b.com", "2", true)));
    }

    @Test
    void nullNameTest() {
        ClientNameContainsFilter nameContainsFilter = new ClientNameContainsFilter("x");
        assertFalse(nameContainsFilter.test(new Client(3, null, "c@c.com", "3", true)));
    }

    @Test
    void clientNameContainsFilterTest(){
        ClientNameContainsFilter clientNameContainsFilter = new ClientNameContainsFilter("a");
        assertTrue(clientNameContainsFilter.test(new Client(1, "Iannis", "iannis@gmail.com", "123", true)));
        assertTrue(clientNameContainsFilter.test(new Client(2,"Bria", "bria@gmail.com", "12345", true)));
        assertFalse(clientNameContainsFilter.test(new Client(3, "Felix", "felix@gmail.com","12", true)));
    }
}
