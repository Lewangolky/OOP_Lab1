package ua.oop.knight.model.ammunition.armor;

import java.math.BigDecimal;
import java.util.Objects;

import ua.oop.knight.model.ammunition.Ammunition;

public abstract class Armor extends Ammunition {

    private final Material material;
    private final int protection;

    protected Armor(String name, double weight, BigDecimal price,
            Material material, int protection) {
        super(name, weight, price);
        if (protection < 0) {
            throw new IllegalArgumentException(
                    "Protection must not be negative: " + protection);
        }
        this.material = Objects.requireNonNull(material,
                "Material must not be null");
        this.protection = protection;
    }

    public Material getMaterial() {
        return material;
    }

    public int getProtection() {
        return protection;
    }

    @Override
    protected String getDetails() {
        return "protection " + protection + ", " + material.getDisplayName();
    }
}
