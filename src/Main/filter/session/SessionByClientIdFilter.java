package Main.filter.session;

import Main.domain.Session;
import Main.filter.AbstractFilter;

public class SessionByClientIdFilter implements AbstractFilter<Session> {
    private final int clientId;

    public SessionByClientIdFilter(int clientId) {
        this.clientId = clientId;
    }

    @Override
    public boolean test(Session item) {
        return item.getClientId() != null && item.getClientId() == clientId;
    }
}
