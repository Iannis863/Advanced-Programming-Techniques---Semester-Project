package Test.service;

import Main.service.UndoService;
import Main.domain.Client;
import Main.domain.Session;
import Main.repository.ClientRepository;
import Main.repository.IRepository;
import Main.repository.SessionRepository;
import Main.service.ClientService;
import Main.service.SessionService;
import Main.validation.ClientValidator;
import Main.validation.SessionValidator;
import Main.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class SessionServiceTest {
    private final UndoService undoService = new UndoService();
    private final ClientService clientService = new ClientService(new ClientRepository(), new SessionRepository(), new ClientValidator(), undoService);
    private final IRepository<Integer, Session> repository = new SessionRepository();
    private final Validator<Session> validator = new SessionValidator(clientService);
    private final SessionService sessionService = new SessionService(repository, validator, undoService);

    @BeforeEach
    public void setUp() {
        clientService.add(new Client(1, "Alice", "alice@example.com", "111", true));
        clientService.add(new Client(2, "Bob", "bob@example.com", "222", true));
        clientService.add(new Client(3, "Carol", "carol@example.com", "333", true));

        sessionService.add(new Session(1, 1, LocalDateTime.of(2024, 1, 10, 10, 0), "Initial consult"));
        sessionService.add(new Session(2, 2, LocalDateTime.of(2024, 2, 15, 12, 30), "Follow-up"));
        sessionService.add(new Session(3, 3, LocalDateTime.of(2024, 3, 20, 9, 15), "Therapy"));
    }

    @Test
    void findByIdTest() {
        Session session = repository.findById(1).isPresent() ? repository.findById(1).get() : new Session(-1, -1, null, "");
        assertEquals(1, session.getClientId());
        Optional<Session> missingSession = repository.findById(99);
        assertTrue(missingSession.isEmpty());
    }

    @Test
    void findAllTest(){
        assertEquals(3, repository.findAll().size());
    }

    @Test
    void addTest() {
        repository.add(new Session(4, 1, LocalDateTime.of(2024, 4, 1, 8, 0), "Check-in"));
        repository.add(new Session(5, 2, LocalDateTime.of(2024, 5, 1, 8, 0), "Review"));
        assertEquals(5, repository.size());
    }

    @Test
    void addIllegalArgumentExceptionTest() {
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () ->
                repository.add(new Session(1, 1, LocalDateTime.now(), "Dup id")));
        assertTrue(illegalArgumentException.getMessage().contains("1"));
    }

    @Test
    void updateTest() {
        repository.update(new Session(1, 1, LocalDateTime.of(2024, 1, 11, 10, 0), "Changed"));
        String description = repository.findById(1).isPresent() ? repository.findById(1).get().getDescription() : "";
        assertEquals("Changed", description);
    }

    @Test
    void updateNoSuchElementExceptionTest(){
        NoSuchElementException noSuchElementException = assertThrows(NoSuchElementException.class, () ->
                repository.update(new Session(99, 1, LocalDateTime.now(), "Missing")));
        assertTrue(noSuchElementException.getMessage().contains("99"));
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
        repository.add(new Session(4, 1, LocalDateTime.of(2024, 4, 1, 8, 0), "Check-in"));
        assertEquals(4, repository.size());
    }

    @Test
    void addValidates() {
        SessionService sessionService = new SessionService(new SessionRepository(), new SessionValidator(clientService), new UndoService());
        assertThrows(RuntimeException.class, () -> sessionService.add(new Session(10, 999, null, " ")));
    }
}
