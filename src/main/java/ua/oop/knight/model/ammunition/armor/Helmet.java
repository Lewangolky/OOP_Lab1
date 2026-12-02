package ua.oop.knight.model.ammunition.armor;

import java.math.BigDecimal;

import ua.oop.knight.model.EquipmentSlot;

public final class Helmet extends Armor {

    private final boolean visor;

    public Helmet(String name, double weight, BigDecimal price,
            Material material, int protection, boolean visor) {
        super(name, weight, price, material, protection);
        this.visor = visor;
    }

    public boolean hasVisor() {
        return visor;
    }

    @Override
    public EquipmentSlot getSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    protected String getDetails() {
        return super.getDetails() + (visor ? ", with visor" : ", open face");
    }
}
