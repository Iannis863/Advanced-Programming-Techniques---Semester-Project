package Main.filter.client;

import Main.domain.Client;
import Main.filter.AbstractFilter;

public class ClientNameContainsFilter implements AbstractFilter<Client> {
    private final String fragment;

    public ClientNameContainsFilter(String fragment) {
        this.fragment = fragment == null ? "" : fragment.toLowerCase();
    }

    @Override
    public boolean test(Client item) {
        return item.getName() != null && item.getName().toLowerCase().contains(fragment);
    }
}
