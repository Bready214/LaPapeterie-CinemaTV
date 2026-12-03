package com.cinematv.drink;

/** Boissons du bar : alcools et diluants. Une bouteille sert {@link #servings} doses. */
public enum Drink {
    VODKA("vodka", "Vodka", 0xE8F2FF, true, 12),
    WHISKY("whisky", "Whisky", 0xB8651B, true, 12),
    RHUM("rhum", "Rhum", 0x8A4A1C, true, 12),
    PASTIS("pastis", "Pastis", 0xE6D35A, true, 12),
    BIERE("biere", "Bière", 0xE0A526, true, 4),
    CHAMPAGNE("champagne", "Champagne", 0xF3E3A0, true, 6),
    JUS_ORANGE("jus_orange", "Jus d'orange", 0xFF9A1F, false, 6),
    JUS_POMME("jus_pomme", "Jus de pomme", 0xE8C45A, false, 6),
    COLA("cola", "Cola", 0x3B1E10, false, 6),
    SODA_ORANGE("soda_orange", "Soda à l'orange", 0xFF7A00, false, 6),
    LIMONADE("limonade", "Limonade", 0xF4F1C8, false, 6),
    GRENADINE("grenadine", "Sirop de grenadine", 0xC8102E, false, 12);

    public final String id, name;
    public final int color, servings;
    public final boolean alcohol;

    Drink(String id, String name, int color, boolean alcohol, int servings) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.alcohol = alcohol;
        this.servings = servings;
    }

    public static Drink byId(String id) {
        for (Drink d : values()) if (d.id.equals(id)) return d;
        return null;
    }
}
