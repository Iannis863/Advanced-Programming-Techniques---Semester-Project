package Main.filter.session;

import Main.domain.Session;
import Main.filter.AbstractFilter;

import java.time.LocalDateTime;

public class SessionByDateRangeFilter implements AbstractFilter<Session> {
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;

    public SessionByDateRangeFilter(LocalDateTime startDate, LocalDateTime endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    public boolean test(Session item) {
        if (item.getDateTime() == null) return false;
        boolean afterStartDate = startDate == null || !item.getDateTime().isBefore(startDate);
        boolean beforeEndDate = endDate == null || !item.getDateTime().isAfter(endDate);
        return afterStartDate && beforeEndDate;
    }
}
