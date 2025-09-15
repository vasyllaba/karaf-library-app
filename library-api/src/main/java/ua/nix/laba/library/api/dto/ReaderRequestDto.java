package ua.nix.laba.library.api.dto;

public class ReaderRequestDto {
    private String name;
    private String email;

    public ReaderRequestDto() {
    }

    public ReaderRequestDto(String name, String email) {
        this.name = name;
        this.email = email;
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
}
