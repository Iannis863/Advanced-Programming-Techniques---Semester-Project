package Test.domain;

import Main.domain.Client;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientTest {

    @Test
    void constructorAndGettersTest() {
        Client client = new Client(1, "Alice", "alice@example.com", "123", true);
        assertEquals(1, client.getId());
        assertEquals("Alice", client.getName());
        assertEquals("alice@example.com", client.getEmail());
        assertEquals("123", client.getPhone());
    }

    @Test
    void settersTest() {
        Client client = new Client(2, "Bob", "b@example.com", "000", true);
        client.setName("Bobby");
        client.setEmail("bobby@example.com");
        client.setPhone("111");
        assertEquals("Bobby", client.getName());
        assertEquals("bobby@example.com", client.getEmail());
        assertEquals("111", client.getPhone());
    }

    @Test
    void equalsTest() {
        Client client = new Client(5, "X", "x@a.com", "1", true);
        Client clientCopy = new Client(5, "X", "x@a.com", "1", true);
        Client differentClient = new Client(6, "Y", "y@a.com", "2", true);
        assertEquals(client, clientCopy);
        assertNotEquals(client, differentClient);
        assertNotEquals(null, client);
        assertNotEquals(new Object(), client);
    }

    @Test
    void toStringTest() {
        Client client = new Client(7, "Carol", "carol@example.com", "555", true);
        String clientAsString = client.toString();
        assertTrue(clientAsString.contains("id=7"));
        assertTrue(clientAsString.contains("Carol"));
        assertTrue(clientAsString.contains("carol@example.com"));
        assertTrue(clientAsString.contains("555"));
    }
}
