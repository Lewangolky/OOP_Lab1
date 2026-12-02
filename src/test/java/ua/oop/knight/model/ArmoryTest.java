package ua.oop.knight.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ua.oop.knight.model.ammunition.Ammunition;
import ua.oop.knight.testutil.AmmunitionFixtures;

class ArmoryTest {

    private final Ammunition helmet = AmmunitionFixtures.helmet();
    private final Ammunition mace = AmmunitionFixtures.mace();

    @Test
    void newArmoryIsEmpty() {
        Armory armory = new Armory();

        assertTrue(armory.isEmpty());
        assertEquals(0, armory.size());
    }

    @Test
    void armoryCanBeFilledFromCollection() {
        Armory armory = new Armory(List.of(helmet, mace));

        assertEquals(List.of(helmet, mace), armory.getItems());
        assertFalse(armory.isEmpty());
    }

    @Test
    void addAppendsItemToEnd() {
        Armory armory = new Armory(List.of(helmet));

        armory.add(mace);

        assertSame(mace, armory.get(1));
        assertEquals(2, armory.size());
    }

    @Test
    void removeTakesItemOut() {
        Armory armory = new Armory(List.of(helmet, mace));

        Ammunition removed = armory.remove(0);

        assertSame(helmet, removed);
        assertEquals(List.of(mace), armory.getItems());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 2})
    void invalidIndexIsRejected(int index) {
        Armory armory = new Armory(List.of(helmet, mace));

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class, () -> armory.get(index));

        assertEquals("No item with number " + (index + 1) + " in the armory",
                e.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> armory.remove(index));
    }

    @Test
    void itemListCannotBeModified() {
        Armory armory = new Armory(List.of(helmet));

        assertThrows(UnsupportedOperationException.class,
                () -> armory.getItems().add(mace));
    }

    @Test
    void nullsAreRejected() {
        assertThrows(NullPointerException.class, () -> new Armory(null));
        assertThrows(NullPointerException.class,
                () -> new Armory().add(null));
    }
}
