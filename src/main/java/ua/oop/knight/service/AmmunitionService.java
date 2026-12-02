package ua.oop.knight.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import ua.oop.knight.model.ammunition.Ammunition;

public class AmmunitionService {

    public static final Comparator<Ammunition> BY_WEIGHT =
            Comparator.comparingDouble(Ammunition::getWeight)
                    .thenComparing(Ammunition::getName);

    public BigDecimal calculateTotalCost(Collection<Ammunition> items) {
        Objects.requireNonNull(items, "Items must not be null");
        return items.stream()
                .map(Ammunition::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Ammunition> sortByWeight(Collection<Ammunition> items) {
        Objects.requireNonNull(items, "Items must not be null");
        List<Ammunition> sorted = new ArrayList<>(items);
        sorted.sort(BY_WEIGHT);
        return sorted;
    }

    public List<Ammunition> findByPriceRange(Collection<Ammunition> items,
            BigDecimal minPrice, BigDecimal maxPrice) {
        Objects.requireNonNull(items, "Items must not be null");
        Objects.requireNonNull(minPrice, "Min price must not be null");
        Objects.requireNonNull(maxPrice, "Max price must not be null");
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Min price " + minPrice + " exceeds max price "
                    + maxPrice);
        }
        return items.stream()
                .filter(item -> item.getPrice().compareTo(minPrice) >= 0)
                .filter(item -> item.getPrice().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
    }
}
