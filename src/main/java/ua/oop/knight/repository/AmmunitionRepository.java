package ua.oop.knight.repository;

import java.util.List;

import ua.oop.knight.model.ammunition.Ammunition;

public interface AmmunitionRepository {

    List<Ammunition> findAll();
}
