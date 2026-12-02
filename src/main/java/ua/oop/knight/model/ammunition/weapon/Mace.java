package ua.oop.knight.model.ammunition.weapon;

import java.math.BigDecimal;

public final class Mace extends Weapon {

    private final boolean spiked;

    public Mace(String name, double weight, BigDecimal price, int damage,
            boolean spiked) {
        super(name, weight, price, damage);
        this.spiked = spiked;
    }

    public boolean isSpiked() {
        return spiked;
    }

    @Override
    protected String getDetails() {
        return super.getDetails() + (spiked ? ", spiked" : ", flanged");
    }
}
