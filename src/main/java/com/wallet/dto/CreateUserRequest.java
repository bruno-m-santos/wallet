package com.wallet.dto;

public class CreateUserRequest {
    private String name;
    private String email;

    public CreateUserRequest(String johnDoe, String mail) {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}