/*
 * EquipmentServiceTest.java
 *
 * Version 1.0
 *
 * 2026-10-10
 */
package ua.oop.knight.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.oop.knight.exception.ConfigurationException;
import ua.oop.knight.exception.OverloadException;
import ua.oop.knight.model.Armory;
import ua.oop.knight.model.EquipmentSlot;
import ua.oop.knight.model.Knight;
import ua.oop.knight.model.ammunition.Ammunition;
import ua.oop.knight.repository.AmmunitionRepository;
import ua.oop.knight.testutil.AmmunitionFixtures;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private AmmunitionRepository repository;

    @Mock
    private Knight knight;

    @InjectMocks
    private EquipmentService service;

    @Test
    void equipPutsEveryItemOnKnightInRepositoryOrder() {
        Ammunition helmet = AmmunitionFixtures.helmet();
        Ammunition sword = AmmunitionFixtures.sword();
        when(repository.findAll()).thenReturn(List.of(helmet, sword));

        service.equip(knight);

        InOrder order = inOrder(knight);
        order.verify(knight).equip(helmet);
        order.verify(knight).equip(sword);
        verifyNoMoreInteractions(knight);
    }

    @Test
    void emptyRepositoryLeavesKnightUntouched() {
        when(repository.findAll()).thenReturn(List.of());

        service.equip(knight);

        verifyNoInteractions(knight);
    }

    @Test
    void overloadIsPropagated() {
        when(repository.findAll()).thenReturn(
                List.of(AmmunitionFixtures.cuirass()));
        when(knight.equip(any())).thenThrow(new OverloadException("heavy"));

        assertThrows(OverloadException.class, () -> service.equip(knight));
    }

    @Test
    void repositoryFailureIsPropagated() {
        when(repository.findAll()).thenThrow(
                new ConfigurationException("broken file"));

        assertThrows(ConfigurationException.class,
                () -> service.equip(knight));
        verifyNoInteractions(knight);
    }

    @Test
    void realKnightReceivesWholeSet() {
        when(repository.findAll()).thenReturn(AmmunitionFixtures.fullSet());
        Knight galahad = new Knight("Sir Galahad", 40);

        service.equip(galahad);

        assertEquals(AmmunitionFixtures.fullSet().size(),
                galahad.getAmmunition().size());
        assertEquals(AmmunitionFixtures.FULL_SET_WEIGHT,
                galahad.getTotalWeight(), 1e-9);
    }

    @Test
    void equipFromArmoryMovesItemToKnight() {
        Knight galahad = new Knight("Sir Galahad", 40);
        Ammunition mace = AmmunitionFixtures.mace();
        Armory armory = new Armory(List.of(AmmunitionFixtures.helmet(), mace));

        Optional<Ammunition> replaced = service.equipFromArmory(galahad,
                armory, 1);

        assertTrue(replaced.isEmpty());
        assertSame(mace, galahad.getItem(EquipmentSlot.MAIN_HAND)
                .orElseThrow());
        assertEquals(1, armory.size());
    }

    @Test
    void equipFromArmoryReturnsReplacedItemToArmory() {
        Knight galahad = new Knight("Sir Galahad", 40);
        Ammunition sword = AmmunitionFixtures.sword();
        Ammunition mace = AmmunitionFixtures.mace();
        galahad.equip(sword);
        Armory armory = new Armory(List.of(mace));

        Optional<Ammunition> replaced = service.equipFromArmory(galahad,
                armory, 0);

        assertSame(sword, replaced.orElseThrow());
        assertEquals(List.of(sword), armory.getItems());
        assertSame(mace, galahad.getItem(EquipmentSlot.MAIN_HAND)
                .orElseThrow());
    }

    @Test
    void equipFromArmoryKeepsItemInArmoryWhenTooHeavy() {
        Knight squire = new Knight("Squire", 1);
        Armory armory = new Armory(List.of(AmmunitionFixtures.cuirass()));

        assertThrows(OverloadException.class,
                () -> service.equipFromArmory(squire, armory, 0));

        assertEquals(1, armory.size());
        assertTrue(squire.getAmmunition().isEmpty());
    }

    @Test
    void unequipToArmoryMovesItemBack() {
        Knight galahad = new Knight("Sir Galahad", 40);
        Ammunition shield = AmmunitionFixtures.shield();
        galahad.equip(shield);
        Armory armory = new Armory();

        Optional<Ammunition> removed = service.unequipToArmory(galahad,
                armory, EquipmentSlot.OFF_HAND);

        assertSame(shield, removed.orElseThrow());
        assertEquals(List.of(shield), armory.getItems());
        assertTrue(galahad.getAmmunition().isEmpty());
    }

    @Test
    void unequipFreeSlotLeavesArmoryUnchanged() {
        Armory armory = new Armory();

        Optional<Ammunition> removed = service.unequipToArmory(
                new Knight("Sir Galahad", 40), armory, EquipmentSlot.HEAD);

        assertTrue(removed.isEmpty());
        assertTrue(armory.isEmpty());
    }

    @Test
    void armoryOperationsRejectNulls() {
        Armory armory = new Armory();

        assertThrows(NullPointerException.class,
                () -> service.equipFromArmory(null, armory, 0));
        assertThrows(NullPointerException.class,
                () -> service.equipFromArmory(knight, null, 0));
        assertThrows(NullPointerException.class, () -> service
                .unequipToArmory(null, armory, EquipmentSlot.HEAD));
        assertThrows(NullPointerException.class, () -> service
                .unequipToArmory(knight, null, EquipmentSlot.HEAD));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class,
                () -> new EquipmentService(null));
        assertThrows(NullPointerException.class, () -> service.equip(null));
    }
}
