package Main.repository.file;

import Main.domain.Client;

public class TextClientRepository extends TextFileRepository<Integer, Client> {
    public TextClientRepository(String filePath) { super(filePath); }

    @Override
    protected Client parseLine(String line) {
        String[] parts = line.split(",", -1);
        int id = Integer.parseInt(parts[0].trim());
        String name = parts.length > 1 ? parts[1].trim() : "";
        String email = parts.length > 2 ? parts[2].trim() : "";
        String phone = parts.length > 3 ? parts[3].trim() : "";
        boolean hasGymMembership = false;
        return new Client(id, name, email, phone, hasGymMembership);
    }

    @Override
    protected String formatLine(Client client) {
        return client.getId() + "," + client.getName() + "," + client.getEmail() + "," + client.getPhone();
    }
}
