package ua.oop.knight.model.ammunition;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

import ua.oop.knight.model.EquipmentSlot;

public abstract class Ammunition {

    /** Layout of a single item line: type, name, weight, price, details. */
    private static final String FORMAT = "%-9s %-20s %6.2f kg %8.2f gold  %s";

    private final String name;
    private final double weight;
    private final BigDecimal price;

    protected Ammunition(String name, double weight, BigDecimal price) {
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(price, "Price must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (!(weight > 0) || Double.isInfinite(weight)) {
            throw new IllegalArgumentException(
                    "Weight must be a positive number: " + weight);
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException(
                    "Price must not be negative: " + price);
        }
        this.name = name.trim();
        this.weight = weight;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getWeight() {
        return weight;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getTypeName() {
        return getClass().getSimpleName();
    }

    public abstract EquipmentSlot getSlot();

    protected abstract String getDetails();

    @Override
    public String toString() {
        return String.format(Locale.ROOT, FORMAT,
                getTypeName(), name, weight, price, getDetails());
    }
}
