package Main.validation;

import Main.domain.Client;
import Main.exceptions.ValidationException;

import java.util.regex.Pattern;

public class ClientValidator implements Validator<Client> {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\n\r\t ]+@[^@\n\r\t ]+\\.[^@\n\r\t ]+$");

    @Override
    public void validate(Client client) {
        if (client == null) throw new ValidationException("Client is null");
        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new ValidationException("Name must not be empty");
        }
        String email = client.getEmail();
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Invalid email format");
        }
        if (client.getPhone() == null || client.getPhone().trim().isEmpty()) {
            throw new ValidationException("Phone must not be empty");
        }
    }
}
