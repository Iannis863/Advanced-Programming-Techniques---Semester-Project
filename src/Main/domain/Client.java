package Main.domain;

import java.io.Serial;
import java.io.Serializable;
import javax.persistence.*;

@Entity
public class Client implements Identifiable<Integer>, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Integer id;
    private String name;
    private String email;
    private String phone;
    private boolean hasGymMembership;

    public Client(Integer id, String name, String email, String phone, boolean hasGymMembership) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.hasGymMembership = hasGymMembership;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean hasGymMembership() {
        return hasGymMembership;
    }

    public void setGymMembership(boolean gymMembership) {
        this.hasGymMembership = gymMembership;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Client client = (Client) other;
        return id.equals(client.id) && name.equals(client.name) && email.equals(client.email) && phone.equals(client.phone);
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", hasGymMembership=" + hasGymMembership +
                '}';
    }
}
