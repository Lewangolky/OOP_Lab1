package ua.oop.knight.repository;

import java.util.Locale;

public enum AmmunitionType {

    HELMET(7),
    CUIRASS(6),
    GAUNTLETS(6),
    GREAVES(6),
    SHIELD(7),
    SWORD(6),
    MACE(6),
    DAGGER(5);

    private final int fieldCount;

    AmmunitionType(int fieldCount) {
        this.fieldCount = fieldCount;
    }

    public int getFieldCount() {
        return fieldCount;
    }

    public static AmmunitionType fromCode(String code) {
        try {
            return valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown ammunition type: " + code, e);
        }
    }
}
