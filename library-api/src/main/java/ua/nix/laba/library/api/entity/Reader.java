package ua.nix.laba.library.api.entity;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Reader {
    private UUID id;
    private String name;
    private String email;
    private LocalDate registrationDate;

    public Reader() {
    }

    public Reader(UUID id, String name, String email, LocalDate registrationDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.registrationDate = registrationDate;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Reader reader = (Reader) o;
        return Objects.equals(id, reader.id) && Objects.equals(name, reader.name) && Objects.equals(email, reader.email) && Objects.equals(registrationDate, reader.registrationDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email, registrationDate);
    }

    @Override
    public String toString() {
        return "Reader{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", email='" + email + '\'' +
            ", registrationDate=" + registrationDate +
            '}';
    }
}
