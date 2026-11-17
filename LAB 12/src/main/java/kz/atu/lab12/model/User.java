package kz.atu.lab12.model;

public record User(int id, String login, String displayName, Role role) {
    public boolean isAdmin() { return role == Role.ADMIN; }
}
