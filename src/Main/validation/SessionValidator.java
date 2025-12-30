package Main.validation;

import Main.domain.Session;
import Main.exceptions.ValidationException;
import Main.service.ClientService;

import java.time.LocalDateTime;

import static Main.constants.ValidationConstants.CLIENT_ID_MIN_VALUE;

public class SessionValidator implements Validator<Session> {
    private final ClientService clientService;

    public SessionValidator(ClientService clientService) {
        this.clientService = clientService;
    }

    @Override
    public void validate(Session session) {
        if (session == null) throw new ValidationException("Session is null");
        if (session.getClientId() == null || session.getClientId() <= CLIENT_ID_MIN_VALUE.getValue()) {
            throw new ValidationException("clientId must be positive");
        }
        if (clientService.getById(session.getClientId()).isEmpty()) {
            throw new ValidationException("client with id " + session.getClientId() + " does not exist");
        }
        LocalDateTime dateTime = session.getDateTime();
        if (dateTime == null) throw new ValidationException("dateTime is required");
        String description = session.getDescription();
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("description must not be empty");
        }
    }
}
