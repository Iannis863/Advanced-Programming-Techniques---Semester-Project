package Test.filter.session;

import Main.domain.Session;
import Main.filter.session.SessionByDateRangeFilter;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class SessionByDateRangeFilterTest {

    @Test
    void nullBoundsIncludeAllTest() {
        SessionByDateRangeFilter dateRangeFilter = new SessionByDateRangeFilter(null, null);
        assertTrue(dateRangeFilter.test(new Session(1, 1, LocalDateTime.of(2024,1,1,0,0), "d")));
    }

    @Test
    void nullItemDateIsExcludedTest() {
        SessionByDateRangeFilter sessionByDateRangeFilter = new SessionByDateRangeFilter(null, null);
        assertFalse(sessionByDateRangeFilter.test(new Session(1, 1, null, "d")));
    }

    @Test
    void boundariesInclusiveTest() {
        LocalDateTime startDate = LocalDateTime.of(2024, 2, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 2, 28, 23, 59);
        SessionByDateRangeFilter sessionByDateRangeFilter = new SessionByDateRangeFilter(startDate, endDate);
        assertTrue(sessionByDateRangeFilter.test(new Session(1, 1, startDate, "d")));
        assertTrue(sessionByDateRangeFilter.test(new Session(2, 1, endDate, "d")));
        assertFalse(sessionByDateRangeFilter.test(new Session(3, 1, startDate.minusSeconds(1), "d")));
        assertFalse(sessionByDateRangeFilter.test(new Session(4, 1, endDate.plusSeconds(1), "d")));
    }
}
