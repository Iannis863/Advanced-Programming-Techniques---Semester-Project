package Test.service;

import Main.service.UndoService;
import Main.domain.Client;
import Main.domain.Session;
import Main.repository.ClientRepository;
import Main.repository.IRepository;
import Main.repository.SessionRepository;
import Main.service.ClientService;
import Main.validation.ClientValidator;
import Main.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ClientServiceTest {
    private final IRepository<Integer, Client> repository = new ClientRepository();
    private final IRepository<Integer, Session> sessionRepository = new SessionRepository();
    private final Validator<Client> validator = new ClientValidator();
    private final UndoService undoService = new UndoService();
    private final ClientService clientService = new ClientService(repository, sessionRepository, validator, undoService);

    @BeforeEach
    public void setUp() {
        clientService.add(new Client(1, "Alice", "alice@example.com", "111", true));
        clientService.add(new Client(2, "Bob", "bob@example.com", "222", true));
        clientService.add(new Client(3, "Carol", "carol@example.com", "333", true));
    }

    @Test
    void findByIdTest() {
        Client client = repository.findById(1).isPresent() ? repository.findById(1).get() : new Client(-1, "", "", "", true);
        assertEquals("Alice", client.getName());
        Optional<Client> missingClient = repository.findById(4);
        assertTrue(missingClient.isEmpty());
    }

    @Test
    void findAllTest(){
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void addTest() {
        repository.add(new Client(4, "A", "a@a.com", "1", true));
        repository.add(new Client(5, "B", "b@b.com", "2", true));
        assertEquals(5, repository.size());
    }

    @Test
    void addIllegalArgumentExceptionTest() {
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () ->
                repository.add(new Client(1, "B", "b@b.com", "2", true)));
        assertTrue(illegalArgumentException.getMessage().contains("1"));
    }

    @Test
    void updateTest() {
        repository.update(new Client(1, "A2", "a2@a.com", "9", true));
        String name = repository.findById(1).isPresent() ? repository.findById(1).get().getName() : "";
        assertEquals("A2", name);
    }

    @Test
    void updateNoSuchElementExceptionTest(){
        NoSuchElementException noSuchElementException = assertThrows(NoSuchElementException.class, () ->
                repository.update(new Client(4, "B", "b@b.com", "2", true)));
        assertTrue(noSuchElementException.getMessage().contains("4"));
    }

    @Test
    void deleteTest() {
        assertTrue(repository.delete(1).isPresent());
        assertFalse(repository.delete(1).isPresent());
        assertEquals(2, repository.size());
        assertTrue(repository.findById(1).isEmpty());
    }

    @Test
    void sizeTest(){
        assertEquals(3, repository.size());
        repository.add(new Client(4, "A", "a@a.com", "1", true));
        assertEquals(4, repository.size());
    }

    @Test
    void addValidates() {
        ClientService clientService = new ClientService(new ClientRepository(), new SessionRepository(), new ClientValidator(), new UndoService());
        assertThrows(RuntimeException.class, () -> clientService.add(new Client(1, " ", "bad", "", true)));
    }

    @Test
    void undoRedoCascadeDeleteTest() {
        // Add a session for client 1
        Session session = new Session(10, 1, LocalDateTime.now(), "Test session");
        sessionRepository.add(session);
        
        assertEquals(1, sessionRepository.findAll().stream().filter(s -> s.getClientId() == 1).count());
        
        // Delete client 1
        clientService.delete(1);
        
        assertFalse(repository.findById(1).isPresent());
        assertEquals(0, sessionRepository.findAll().stream().filter(s -> s.getClientId() == 1).count());
        
        // Undo
        clientService.undo();
        
        assertTrue(repository.findById(1).isPresent());
        assertEquals(1, sessionRepository.findAll().stream().filter(s -> s.getClientId() == 1).count());
        
        // Redo
        clientService.redo();
        
        assertFalse(repository.findById(1).isPresent());
        assertEquals(0, sessionRepository.findAll().stream().filter(s -> s.getClientId() == 1).count());
    }
}
