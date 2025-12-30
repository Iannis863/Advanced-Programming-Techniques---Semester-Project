package Main.service;

import Main.domain.Client;
import Main.domain.Session;
import Main.filter.AbstractFilter;
import Main.repository.FilteredRepository;
import Main.repository.IRepository;
import Main.repository.database.ClientDataBaseRepository;
import Main.validation.Validator;

import java.util.*;
import java.util.stream.Collectors;

public class ClientService implements IService<Client>{
    private final IRepository<Integer, Client> clientRepository;
    private final IRepository<Integer, Session> sessionRepository;
    private final FilteredRepository<Integer, Client> filteredRepository;
    private final Validator<Client> validator;

    public ClientService(IRepository<Integer, Client> repository, IRepository<Integer, Session> sessionRepository, Validator<Client> validator) {
        this.clientRepository = repository;
        this.filteredRepository = new FilteredRepository<>(repository);
        this.sessionRepository = sessionRepository;
        this.validator = validator;
    }

    public Collection<Client> getAll() {
        return clientRepository.findAll();
    }

    public Optional<Client> getById(int id) {
        return clientRepository.findById(id);
    }

    public void add(Client client) {
        validator.validate(client);
        clientRepository.add(new Client(client.getId(), client.getName(), client.getEmail(), client.getPhone(), client.hasGymMembership()));
    }

    public void update(Client client) {
        validator.validate(client);
        clientRepository.update(new Client(client.getId(), client.getName(), client.getEmail(), client.getPhone(), client.hasGymMembership()));
    }

    public Optional<Client> delete(int id) {
        List<Session> sessions = new ArrayList<>(sessionRepository.findAll());
        for (Session session : sessions) {
            if (session.getClientId() != null && session.getClientId().equals(id)) {
                sessionRepository.delete(session.getId());
            }
        }
        return clientRepository.delete(id);
    }

    public List<Client> filter(AbstractFilter<Client> filter) {
        return filteredRepository.filter(filter);
    }

    public Map<Integer, Client> getClientMap() {
        return clientRepository.findAll()
                .stream()
                .collect(Collectors.toMap(Client::getId, client -> client));
    }

    public void updateClients(int threadCount) {
        List<Client> allClients = new ArrayList<>(clientRepository.findAll());
        List<Client> targets = allClients.stream()
                .filter(client -> client.getName().equalsIgnoreCase("Ana") || client.getName().equalsIgnoreCase("Alex"))
                .peek(client -> client.setGymMembership(true))
                .collect(Collectors.toList());
        if (targets.isEmpty()) return;
        int totalSize = targets.size();
        int chunkSize = (int) Math.ceil((double) totalSize / threadCount);
        List<Thread> activeThreads = new ArrayList<>();
        for (int i = 0; i < totalSize; i += chunkSize) {
            int end = Math.min(i + chunkSize, totalSize);
            List<Client> partition = targets.subList(i, end);
            Thread thread = new Thread(() -> {
                ((ClientDataBaseRepository) clientRepository).updateBatch(partition);
            });
            activeThreads.add(thread);
            thread.start();
        }
        for (Thread thread : activeThreads) {
            try {
                thread.join();
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Thread interrupted while updating clients", interruptedException);
            }
        }
    }

    public void generateData(int count) {
        String[] names = {"Ana", "Alex", "John", "Maria", "Eva", "Daniel"};
        Random random = new Random();
        for (int i = 1; i <= count; i++) {
            String name = names[random.nextInt(names.length)];
            clientRepository.add(new Client(null, name, "user" + i + "@gmail.com", "07" + i, false));
        }
    }
}
