package kz.atu.lab12.model;

public record Review(int id, int restaurantId, String restaurantName, int userId,
                     String authorName, int rating, String comment,
                     ReviewStatus status, String createdAt) {}
