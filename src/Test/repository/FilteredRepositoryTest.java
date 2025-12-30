package Test.repository;

import Main.domain.Client;
import Main.domain.Session;
import Main.filter.client.ClientEmailDomainFilter;
import Main.filter.client.ClientNameContainsFilter;
import Main.filter.session.SessionByClientIdFilter;
import Main.filter.session.SessionByDateRangeFilter;
import Main.repository.FilteredRepository;
import Main.repository.InMemoryRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FilteredRepositoryTest {

    @Test
    void FilterClientTest() {
        InMemoryRepository<Integer, Client> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Client(1, "Alice", "a@a.com", "1", true));
        inMemoryRepository.add(new Client(2, "Bob", "b@b.com", "2", true));
        inMemoryRepository.add(new Client(3, "Alfred", "al@al.com", "3", true));

        FilteredRepository<Integer, Client> clientFilteredRepository = new FilteredRepository<>(inMemoryRepository);
        inMemoryRepository.add(new Client(4, "Charlie", "c@c.com", "4", true));

        List<Client> resultClientList = clientFilteredRepository.filter(new ClientNameContainsFilter("al"));
        assertEquals(2, resultClientList.size());
        assertTrue(resultClientList.stream().anyMatch(c -> c.getName().equals("Alice")));
        assertTrue(resultClientList.stream().anyMatch(c -> c.getName().equals("Alfred")));
        assertFalse(resultClientList.stream().anyMatch(c -> c.getName().equals("Charlie")));

        resultClientList = clientFilteredRepository.filter(new ClientEmailDomainFilter("a.com"));
        assertEquals(1, resultClientList.size());
        assertTrue(resultClientList.stream().anyMatch(c -> c.getName().equals("Alice")));
    }

    @Test
    void FilterSessionsTest(){
        LocalDateTime startDate = LocalDateTime.of(2020, 1, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2020, 1, 31, 23, 59);

        InMemoryRepository<Integer, Session> inMemoryRepository = new InMemoryRepository<>();
        inMemoryRepository.add(new Session(1, 1, startDate, "desc"));
        inMemoryRepository.add(new Session(2, 2, endDate, "desc"));
        inMemoryRepository.add(new Session(3, 3, endDate.plusDays(1), "desc"));

        FilteredRepository<Integer, Session> filtered = new FilteredRepository<>(inMemoryRepository);
        inMemoryRepository.add(new Session(4, 1, endDate.minusDays(1), "desc"));

        List<Session> resultSessionList = filtered.filter(new SessionByClientIdFilter(1));
        assertEquals(1, resultSessionList.size());
        assertTrue(resultSessionList.stream().anyMatch(s -> s.getId() == 1));

        resultSessionList = filtered.filter(new SessionByDateRangeFilter(startDate, endDate));
        assertEquals(2, resultSessionList.size());
        assertTrue(resultSessionList.stream().anyMatch(s -> s.getId() == 1));
        assertTrue(resultSessionList.stream().anyMatch(s -> s.getId() == 2));
        assertFalse(resultSessionList.stream().anyMatch(s -> s.getId() == 3));
        assertFalse(resultSessionList.stream().anyMatch(s -> s.getId() == 4));
    }
}
