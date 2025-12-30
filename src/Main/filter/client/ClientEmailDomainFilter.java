package Main.filter.client;

import Main.domain.Client;
import Main.filter.AbstractFilter;
import static Main.constants.ValidationConstants.AT_POSITION_MIN_VALUE;

public class ClientEmailDomainFilter implements AbstractFilter<Client> {
    private final String domain;

    public ClientEmailDomainFilter(String domain) {
        this.domain = domain == null ? "" : domain.toLowerCase();
    }

    @Override
    public boolean test(Client item) {
        if (item.getEmail() == null) return false;
        int at = item.getEmail().lastIndexOf('@');
        if (at < AT_POSITION_MIN_VALUE.getValue() || at == item.getEmail().length() - 1) return false;
        String itemDomain = item.getEmail().substring(at + 1).toLowerCase();
        return itemDomain.equals(domain);
    }
}
