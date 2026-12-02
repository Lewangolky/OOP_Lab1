package ua.oop.knight.model;

public enum EquipmentSlot {

    HEAD("Head"),
    BODY("Body"),
    HANDS("Hands"),
    LEGS("Legs"),
    MAIN_HAND("Main hand"),
    OFF_HAND("Off hand"),
    BELT("Belt");

    private final String displayName;

    EquipmentSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
