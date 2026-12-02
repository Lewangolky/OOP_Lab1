package ua.oop.knight.model.ammunition.armor;

import java.math.BigDecimal;

import ua.oop.knight.model.EquipmentSlot;

public final class Gauntlets extends Armor {

    public Gauntlets(String name, double weight, BigDecimal price,
            Material material, int protection) {
        super(name, weight, price, material, protection);
    }

    @Override
    public EquipmentSlot getSlot() {
        return EquipmentSlot.HANDS;
    }
}
