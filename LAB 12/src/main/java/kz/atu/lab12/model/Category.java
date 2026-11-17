package kz.atu.lab12.model;

/** Тип заведения и его значок на карте. */
public enum Category {
    FASTFOOD("🍔", "Фастфуд"),
    BAKERY("🥐", "Выпечка"),
    SUSHI("🍱", "Суши-ресторан"),
    CHINESE("🍛", "Китайская кухня"),
    PIZZERIA("🍕", "Пиццерия"),
    CINEMA("🍿", "Кинотеатр"),
    RAMEN("🍜", "Раменная"),
    CONFECTIONERY("🍩", "Кондитерская"),
    RESTAURANT("🍽️", "Ресторан"),
    COFFEE("☕", "Кофейня"),
    KAZAKH("🍖", "Национальная кухня"),
    PUB("🍺", "Паб / бар");

    private final String emoji;
    private final String title;

    Category(String emoji, String title) {
        this.emoji = emoji;
        this.title = title;
    }

    public String emoji() { return emoji; }
    public String title() { return title; }

    @Override
    public String toString() { return emoji + " " + title; }
}
