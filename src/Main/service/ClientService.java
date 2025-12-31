package Main.service;

import Main.action.*;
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
    private final UndoService undoService;

    public ClientService(IRepository<Integer, Client> repository, IRepository<Integer, Session> sessionRepository, Validator<Client> validator, UndoService undoService) {
        this.clientRepository = repository;
        this.filteredRepository = new FilteredRepository<>(repository);
        this.sessionRepository = sessionRepository;
        this.validator = validator;
        this.undoService = undoService;
    }

    public Collection<Client> getAll() {
        return clientRepository.findAll();
    }

    public Optional<Client> getById(int id) {
        return clientRepository.findById(id);
    }

    public void add(Client client) {
        validator.validate(client);
        Action action = new AddAction<>(clientRepository, client);
        undoService.executeAction(action);
    }

    public void update(Client client) {
        validator.validate(client);
        Optional<Client> oldClient = clientRepository.findById(client.getId());
        if (oldClient.isPresent()) {
            Action action = new UpdateAction<>(clientRepository, oldClient.get(), client);
            undoService.executeAction(action);
        }
    }

    public Optional<Client> delete(int id) {
        Optional<Client> clientToDelete = clientRepository.findById(id);
        if (clientToDelete.isPresent()) {
            CompositeAction compositeAction = new CompositeAction();
            List<Session> sessions = new ArrayList<>(sessionRepository.findAll());
            List<Session> clientSessions = sessions.stream()
                    .filter(session -> session.getClientId() != null && session.getClientId().equals(id))
                    .toList();
            for (Session session : clientSessions) {
                compositeAction.addCommand(new DeleteAction<>(sessionRepository, session));
            }
            compositeAction.addCommand(new DeleteAction<>(clientRepository, clientToDelete.get()));
            undoService.executeAction(compositeAction);
            return clientToDelete;
        }
        return Optional.empty();
    }

    public void undo() {
        undoService.undo();
    }

    public void redo() {
        undoService.redo();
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
