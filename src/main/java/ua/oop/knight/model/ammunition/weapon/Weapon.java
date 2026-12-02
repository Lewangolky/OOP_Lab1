package ua.oop.knight.model.ammunition.weapon;

import java.math.BigDecimal;

import ua.oop.knight.model.EquipmentSlot;
import ua.oop.knight.model.ammunition.Ammunition;

public abstract class Weapon extends Ammunition {

    private final int damage;

    protected Weapon(String name, double weight, BigDecimal price,
            int damage) {
        super(name, weight, price);
        if (damage <= 0) {
            throw new IllegalArgumentException(
                    "Damage must be positive: " + damage);
        }
        this.damage = damage;
    }

    public int getDamage() {
        return damage;
    }

    @Override
    public EquipmentSlot getSlot() {
        return EquipmentSlot.MAIN_HAND;
    }

    @Override
    protected String getDetails() {
        return "damage " + damage;
    }
}
