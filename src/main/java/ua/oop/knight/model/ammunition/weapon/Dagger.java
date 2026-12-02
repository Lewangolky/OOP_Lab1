package ua.oop.knight.model.ammunition.weapon;

import java.math.BigDecimal;

import ua.oop.knight.model.EquipmentSlot;

public final class Dagger extends Weapon {

    public Dagger(String name, double weight, BigDecimal price, int damage) {
        super(name, weight, price, damage);
    }

    @Override
    public EquipmentSlot getSlot() {
        return EquipmentSlot.BELT;
    }
}
