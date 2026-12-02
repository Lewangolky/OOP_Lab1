package ua.oop.knight.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import ua.oop.knight.exception.OverloadException;
import ua.oop.knight.model.ammunition.Ammunition;

public class Knight {

    private static final double WEIGHT_EPSILON = 1e-9;

    private final String name;
    private final double maxCarryWeight;
    private final Map<EquipmentSlot, Ammunition> equipment =
            new EnumMap<>(EquipmentSlot.class);

    public Knight(String name, double maxCarryWeight) {
        Objects.requireNonNull(name, "Name must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (!(maxCarryWeight > 0) || Double.isInfinite(maxCarryWeight)) {
            throw new IllegalArgumentException(
                    "Max carry weight must be a positive number: "
                    + maxCarryWeight);
        }
        this.name = name.trim();
        this.maxCarryWeight = maxCarryWeight;
    }

    public String getName() {
        return name;
    }

    public double getMaxCarryWeight() {
        return maxCarryWeight;
    }

    public Optional<Ammunition> equip(Ammunition item) {
        Objects.requireNonNull(item, "Item must not be null");
        EquipmentSlot slot = item.getSlot();
        Ammunition current = equipment.get(slot);
        double freedWeight = (current == null) ? 0 : current.getWeight();
        double newWeight = getTotalWeight() - freedWeight + item.getWeight();
        if (newWeight - maxCarryWeight > WEIGHT_EPSILON) {
            throw new OverloadException(String.format(Locale.ROOT,
                    "%s cannot carry %s: %.2f kg exceeds the limit of %.2f kg",
                    name, item.getName(), newWeight, maxCarryWeight));
        }
        return Optional.ofNullable(equipment.put(slot, item));
    }

    public Optional<Ammunition> unequip(EquipmentSlot slot) {
        Objects.requireNonNull(slot, "Slot must not be null");
        return Optional.ofNullable(equipment.remove(slot));
    }

    public Optional<Ammunition> getItem(EquipmentSlot slot) {
        Objects.requireNonNull(slot, "Slot must not be null");
        return Optional.ofNullable(equipment.get(slot));
    }

    public List<Ammunition> getAmmunition() {
        return List.copyOf(equipment.values());
    }

    public double getTotalWeight() {
        return equipment.values().stream()
                .mapToDouble(Ammunition::getWeight)
                .sum();
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "%s (items: %d, weight: %.2f/%.2f kg)", name,
                equipment.size(), getTotalWeight(), maxCarryWeight);
    }
}
