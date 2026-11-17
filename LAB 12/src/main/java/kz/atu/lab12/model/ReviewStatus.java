package kz.atu.lab12.model;

public enum ReviewStatus {
    PENDING("⏳ На проверке"),
    APPROVED("✅ Подтверждён"),
    REJECTED("❌ Отклонён");

    private final String title;

    ReviewStatus(String title) { this.title = title; }

    public String title() { return title; }
}
