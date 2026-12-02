/*
 * Sword.java
 *
 * Version 1.0
 *
 * 2026-10-10
 */
package ua.oop.knight.model.ammunition.weapon;

import java.math.BigDecimal;

public final class Sword extends Weapon {

    private final int bladeLength;

    public Sword(String name, double weight, BigDecimal price, int damage,
            int bladeLength) {
        super(name, weight, price, damage);
        if (bladeLength <= 0) {
            throw new IllegalArgumentException(
                    "Blade length must be positive: " + bladeLength);
        }
        this.bladeLength = bladeLength;
    }

    public int getBladeLength() {
        return bladeLength;
    }

    @Override
    protected String getDetails() {
        return super.getDetails() + ", blade " + bladeLength + " cm";
    }
}
