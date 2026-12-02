package ua.oop.knight.model.ammunition.armor;

public enum Material {

    LEATHER("leather"),
    CHAIN_MAIL("chain mail"),
    IRON("iron"),
    STEEL("steel");

    private final String displayName;

    Material(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
