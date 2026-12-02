package ua.oop.knight.model.ammunition.armor;

import java.math.BigDecimal;

import ua.oop.knight.model.EquipmentSlot;

public final class Shield extends Armor {

    public static final int MAX_BLOCK_CHANCE = 100;

    private final int blockChance;

    public Shield(String name, double weight, BigDecimal price,
            Material material, int protection, int blockChance) {
        super(name, weight, price, material, protection);
        if (blockChance < 0 || blockChance > MAX_BLOCK_CHANCE) {
            throw new IllegalArgumentException(
                    "Block chance must be within 0..100: " + blockChance);
        }
        this.blockChance = blockChance;
    }

    public int getBlockChance() {
        return blockChance;
    }

    @Override
    public EquipmentSlot getSlot() {
        return EquipmentSlot.OFF_HAND;
    }

    @Override
    protected String getDetails() {
        return super.getDetails() + ", block " + blockChance + "%";
    }
}
