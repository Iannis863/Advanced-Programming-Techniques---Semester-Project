package Test.repository;

import Main.domain.Client;
import Main.repository.InMemoryRepository;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryRepositoryTest {

    @Test
    void findByIdTest() {
        InMemoryRepository<Integer,Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        Client client = inMemoryRepository.findById(1).isPresent() ? inMemoryRepository.findById(1).get() : new Client(-1, "", "", "", true);
        assertEquals("A", client.getName());
        Optional<Client> missingClient = inMemoryRepository.findById(2);
        assertTrue(missingClient.isEmpty());
    }

    @Test
    void findAllTest(){
        InMemoryRepository<Integer,Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        inMemoryRepository.add(new Client(2, "B", "b@b.com", "2", true));
        assertEquals(2, inMemoryRepository.findAll().size());
    }

    @Test
    void addTest() {
        InMemoryRepository<Integer, Client> inMemoryRepository = new InMemoryRepository<>();
        assertEquals(0, inMemoryRepository.size());
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        inMemoryRepository.add(new Client(2, "B", "b@b.com", "2", true));
        assertEquals(2, inMemoryRepository.size());
    }

    @Test
    void addIllegalArgumentExceptionTest() {
        InMemoryRepository<Integer, Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () ->
                inMemoryRepository.add(new Client(1, "B", "b@b.com", "2", true)));
        assertTrue(illegalArgumentException.getMessage().contains("1"));
    }

    @Test
    void updateTest() {
        InMemoryRepository<Integer, Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        inMemoryRepository.update(new Client(1, "A2", "a2@a.com", "9", true));
        String name = inMemoryRepository.findById(1).isPresent() ? inMemoryRepository.findById(1).get().getName() : "";
        assertEquals("A2", name);
    }

    @Test
    void updateNoSuchElementExceptionTest(){
        InMemoryRepository<Integer, Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        NoSuchElementException noSuchElementException = assertThrows(NoSuchElementException.class, () ->
                inMemoryRepository.update(new Client(2, "B", "b@b.com", "2", true)));
        assertTrue(noSuchElementException.getMessage().contains("2"));
    }

    @Test
    void deleteTest() {
        InMemoryRepository<Integer, Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        assertTrue(inMemoryRepository.delete(1).isPresent());
        assertFalse(inMemoryRepository.delete(1).isPresent());
        assertEquals(0, inMemoryRepository.size());
        assertTrue(inMemoryRepository.findById(1).isEmpty());
    }

    @Test
    void sizeTest(){
        InMemoryRepository<Integer,Client> inMemoryRepository = new InMemoryRepository<>();
        assertEquals(0, inMemoryRepository.size());
        inMemoryRepository.add(new Client(1, "A", "a@a.com", "1", true));
        assertEquals(1, inMemoryRepository.size());
    }
}
