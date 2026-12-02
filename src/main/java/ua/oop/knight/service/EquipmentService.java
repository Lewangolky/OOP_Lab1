package ua.oop.knight.service;

import java.util.Objects;
import java.util.Optional;

import ua.oop.knight.model.Armory;
import ua.oop.knight.model.EquipmentSlot;
import ua.oop.knight.model.Knight;
import ua.oop.knight.model.ammunition.Ammunition;
import ua.oop.knight.repository.AmmunitionRepository;

public class EquipmentService {

    private final AmmunitionRepository repository;

    public EquipmentService(AmmunitionRepository repository) {
        this.repository = Objects.requireNonNull(repository,
                "Repository must not be null");
    }

    public void equip(Knight knight) {
        Objects.requireNonNull(knight, "Knight must not be null");
        for (Ammunition item : repository.findAll()) {
            knight.equip(item);
        }
    }

    public Optional<Ammunition> equipFromArmory(Knight knight, Armory armory,
            int index) {
        Objects.requireNonNull(knight, "Knight must not be null");
        Objects.requireNonNull(armory, "Armory must not be null");
        Ammunition item = armory.get(index);
        Optional<Ammunition> replaced = knight.equip(item);
        armory.remove(index);
        replaced.ifPresent(armory::add);
        return replaced;
    }

    public Optional<Ammunition> unequipToArmory(Knight knight, Armory armory,
            EquipmentSlot slot) {
        Objects.requireNonNull(knight, "Knight must not be null");
        Objects.requireNonNull(armory, "Armory must not be null");
        Optional<Ammunition> removed = knight.unequip(slot);
        removed.ifPresent(armory::add);
        return removed;
    }
}
