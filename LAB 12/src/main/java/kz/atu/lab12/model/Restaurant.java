package kz.atu.lab12.model;

/** avgRating — средняя оценка (1..10) по ПОДТВЕРЖДЁННЫМ отзывам; reviewCount — их количество. */
public record Restaurant(int id, String name, String cuisine, Category category,
                         String address, double lat, double lon,
                         double avgRating, int reviewCount) {}
