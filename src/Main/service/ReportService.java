package Main.service;

import Main.domain.Client;
import Main.domain.Session;

import java.util.*;
import java.util.stream.Collectors;

public class ReportService {

    private final ClientService clientService;
    private final SessionService sessionService;

    public ReportService(ClientService clientService, SessionService sessionService) {
        this.clientService = clientService;
        this.sessionService = sessionService;
    }

    public Map<Client, Long> sessionsPerClient() {
        Map<Integer, Client> map = clientService.getClientMap();
        return sessionService.getAll().stream()
                .collect(Collectors.groupingBy(
                        Session::getClientId,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .filter(entry -> map.containsKey(entry.getKey()))
                .collect(Collectors.toMap(
                        entry -> map.get(entry.getKey()),
                        Map.Entry::getValue
                ));
    }

    public List<Client> clientsWithMoreThanNSessions(long n) {
        return sessionsPerClient().entrySet().stream()
                .filter(entry -> entry.getValue() > n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public List<Client> clientsWithNoSessions() {
        Set<Integer> clientsWithSessions = sessionService.getAll().stream()
                .map(Session::getClientId)
                .collect(Collectors.toSet());
        return clientService.getClientMap().values().stream()
                .filter(client -> !clientsWithSessions.contains(client.getId()))
                .collect(Collectors.toList());
    }

    public Map<Client, Optional<Session>> latestSessionPerClient() {
        Map<Integer, Client> map = clientService.getClientMap();
        return sessionService.getAll().stream()
                .collect(Collectors.groupingBy(
                        Session::getClientId,
                        Collectors.maxBy(Comparator.comparing(Session::getDateTime))
                ))
                .entrySet().stream()
                .filter(entry -> map.containsKey(entry.getKey()))
                .collect(Collectors.toMap(
                        entry -> map.get(entry.getKey()),
                        Map.Entry::getValue
                ));
    }

    public double averageSessionsPerClient() {
        Map<Integer, Client> map = clientService.getClientMap();
        if (map.isEmpty()) return 0.0;
        long totalSessions = sessionService.getAll().size();
        long totalClients = map.size();
        return (double) totalSessions / totalClients;
    }
}
