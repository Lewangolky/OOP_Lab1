package ua.oop.knight.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import ua.oop.knight.model.ammunition.Ammunition;

public class Armory {

    private final List<Ammunition> items = new ArrayList<>();

    public Armory() {
    }

    public Armory(Collection<Ammunition> items) {
        Objects.requireNonNull(items, "Items must not be null");
        items.forEach(this::add);
    }

    public void add(Ammunition item) {
        items.add(Objects.requireNonNull(item, "Item must not be null"));
    }

    public Ammunition get(int index) {
        checkIndex(index);
        return items.get(index);
    }

    public Ammunition remove(int index) {
        checkIndex(index);
        return items.remove(index);
    }

    public List<Ammunition> getItems() {
        return List.copyOf(items);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("No item with number "
                    + (index + 1) + " in the armory");
        }
    }
}
