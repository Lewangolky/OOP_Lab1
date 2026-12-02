package ua.oop.knight.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.oop.knight.model.Armory;
import ua.oop.knight.model.EquipmentSlot;
import ua.oop.knight.model.Knight;
import ua.oop.knight.model.ammunition.Ammunition;
import ua.oop.knight.model.ammunition.weapon.Mace;
import ua.oop.knight.repository.AmmunitionParser;
import ua.oop.knight.repository.AmmunitionRepository;
import ua.oop.knight.service.AmmunitionService;
import ua.oop.knight.service.EquipmentService;
import ua.oop.knight.testutil.AmmunitionFixtures;

@ExtendWith(MockitoExtension.class)
class ConsoleMenuTest {

    private static final String NL = System.lineSeparator();

    @Mock
    private AmmunitionService ammunitionService;

    @Mock
    private AmmunitionRepository repository;

    private EquipmentService equipmentService;
    private AmmunitionParser parser;
    private Knight knight;
    private Armory armory;
    private Ammunition helmet;
    private Ammunition dagger;
    private Ammunition sword;
    private Ammunition mace;

    @BeforeEach
    void setUp() {
        equipmentService = new EquipmentService(repository);
        parser = new AmmunitionParser();
        knight = new Knight("Sir Galahad", 40);
        helmet = AmmunitionFixtures.helmet();
        dagger = AmmunitionFixtures.dagger();
        sword = AmmunitionFixtures.sword();
        mace = AmmunitionFixtures.mace();
        knight.equip(helmet);
        knight.equip(dagger);
        armory = new Armory(List.of(sword, mace));
    }

    @Test
    void exitOptionSaysFarewell() {
        String output = run("0");

        assertTrue(output.startsWith("Knight: " + knight + NL));
        assertTrue(output.contains("1 - Show equipment and total cost"));
        assertTrue(output.contains("3 - Equip item from armory"));
        assertTrue(output.contains("Farewell!"));
        verifyNoInteractions(ammunitionService);
    }

    @Test
    void menuStopsWhenInputEnds() {
        String output = run("");

        assertTrue(output.endsWith("> "));
        assertFalse(output.contains("Farewell!"));
    }

    @Test
    void unknownOptionIsReportedAndMenuContinues() {
        String output = run("9", "0");

        assertTrue(output.contains("Unknown option: 9"));
        assertTrue(output.contains("Farewell!"));
    }

    @Test
    void showEquipmentPrintsSlotsWeightAndCost() {
        when(ammunitionService.calculateTotalCost(knight.getAmmunition()))
                .thenReturn(new BigDecimal("160"));

        String output = run(" 1 ", "0");

        assertTrue(output.contains("Equipment of Sir Galahad:"));
        assertTrue(output.contains("  Head:      " + helmet + NL));
        assertTrue(output.contains("  Belt:      " + dagger + NL));
        assertTrue(output.contains("Total weight: 2.90 of 40.00 kg"));
        assertTrue(output.contains("Total cost: 160.00 gold"));
    }

    @Test
    void showArmoryPrintsNumberedItems() {
        String output = run("2", "0");

        assertTrue(output.contains("Armory:" + NL + "   1. " + sword + NL
                + "   2. " + mace + NL));
    }

    @Test
    void showEmptyArmory() {
        armory = new Armory();

        String output = run("2", "0");

        assertTrue(output.contains("Armory:" + NL + "  empty" + NL));
    }

    @Test
    void equipMovesItemFromArmoryToKnight() {
        String output = run("3", "2", "0");

        assertTrue(output.contains("Sir Galahad put on Flanged Mace"));
        assertSame(mace, knight.getItem(EquipmentSlot.MAIN_HAND)
                .orElseThrow());
        assertEquals(List.of(sword), armory.getItems());
    }

    @Test
    void equipReturnsReplacedItemToArmory() {
        knight.equip(sword);
        armory = new Armory(List.of(mace));

        String output = run("3", "1", "0");

        assertTrue(output.contains("Longsword returned to the armory"));
        assertEquals(List.of(sword), armory.getItems());
    }

    @Test
    void equipTooHeavyItemIsReported() {
        knight = new Knight("Squire", 3);
        armory = new Armory(List.of(AmmunitionFixtures.cuirass()));

        String output = run("3", "1", "0");

        assertTrue(output.contains("Error: Squire cannot carry"));
        assertEquals(1, armory.size());
    }

    @Test
    void equipFromEmptyArmoryDoesNotAskForNumber() {
        armory = new Armory();

        String output = run("3", "0");

        assertFalse(output.contains("Item number: "));
        assertTrue(output.contains("Farewell!"));
    }

    @Test
    void invalidItemNumbersAreRejected() {
        String output = run("3", "abc", "3", "7", "3", "0", "0");

        assertTrue(output.contains("Invalid number: abc"));
        assertTrue(output.contains("Invalid number: 7"));
        assertTrue(output.contains("Invalid number: 0"));
        assertEquals(2, armory.size());
    }

    @Test
    void inputEndingWhileReadingNumberStopsMenu() {
        String output = run("3");

        assertTrue(output.endsWith("> "));
        assertEquals(2, armory.size());
    }

    @Test
    void unequipMovesItemToArmory() {
        String output = run("4", "1", "0");

        assertTrue(output.contains("Worn ammunition:" + NL + "   1. "
                + helmet));
        assertTrue(output.contains("Great Helm returned to the armory"));
        assertTrue(knight.getItem(EquipmentSlot.HEAD).isEmpty());
        assertEquals(List.of(sword, mace, helmet), armory.getItems());
    }

    @Test
    void unequipWithInvalidNumberChangesNothing() {
        String output = run("4", "5", "0");

        assertTrue(output.contains("Invalid number: 5"));
        assertEquals(2, knight.getAmmunition().size());
    }

    @Test
    void addParsesRecordIntoArmory() {
        String output = run("5", "MACE;Morning Star;2.6;160;44;true", "0");

        assertTrue(output.contains("SWORD;name;weight;price;damage;"));
        assertTrue(output.contains("Added to the armory: Morning Star"));
        Mace added = (Mace) armory.get(2);
        assertTrue(added.isSpiked());
    }

    @Test
    void addInvalidRecordIsReported() {
        String output = run("5", "BOW;Longbow;1;50;30", "0");

        assertTrue(output.contains("Error: Unknown ammunition type: BOW"));
        assertEquals(2, armory.size());
    }

    @Test
    void addStopsWhenInputEnds() {
        String output = run("5");

        assertTrue(output.endsWith("> "));
        assertEquals(2, armory.size());
    }

    @Test
    void removeDeletesItemFromArmory() {
        String output = run("6", "1", "0");

        assertTrue(output.contains("Removed from the armory: Longsword"));
        assertEquals(List.of(mace), armory.getItems());
    }

    @Test
    void removeWithInvalidNumberChangesNothing() {
        String output = run("6", "x", "0");

        assertTrue(output.contains("Invalid number: x"));
        assertEquals(2, armory.size());
    }

    @Test
    void sortByWeightPrintsItemsInReturnedOrder() {
        when(ammunitionService.sortByWeight(knight.getAmmunition()))
                .thenReturn(List.of(dagger, helmet));

        String output = run("7", "0");

        assertTrue(output.contains("from the lightest to the heaviest:" + NL
                + "  " + dagger + NL + "  " + helmet + NL));
    }

    @Test
    void findByPriceRangePassesBoundsToService() {
        when(ammunitionService.findByPriceRange(knight.getAmmunition(),
                new BigDecimal("100"), new BigDecimal("200.5")))
                .thenReturn(List.of(helmet));

        String output = run("8", "100", " 200.5 ", "0");

        assertTrue(output.contains("Min price: Max price: "));
        assertTrue(output.contains("Ammunition priced from 100 to 200.5:"
                + NL + "  " + helmet + NL));
    }

    @Test
    void findByPriceRangeReportsWhenNothingFound() {
        when(ammunitionService.findByPriceRange(any(), any(), any()))
                .thenReturn(List.of());

        String output = run("8", "1000", "2000", "0");

        assertTrue(output.contains("  nothing found"));
    }

    @Test
    void findByPriceRangePrintsServiceError() {
        when(ammunitionService.findByPriceRange(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Bad range"));

        String output = run("8", "200", "100", "0");

        assertTrue(output.contains("Error: Bad range"));
        assertTrue(output.contains("Farewell!"));
    }

    @Test
    void invalidPricesAreRejected() {
        String output = run("8", "cheap", "8", "10", "a lot", "0");

        assertTrue(output.contains("Invalid price: cheap"));
        assertTrue(output.contains("Invalid price: a lot"));
        verifyNoInteractions(ammunitionService);
    }

    @Test
    void inputEndingWhileReadingPriceSkipsSearch() {
        String afterMin = run("8");
        String afterMax = run("8", "10");

        assertFalse(afterMin.contains("Max price: "));
        assertTrue(afterMax.contains("Max price: "));
        verifyNoInteractions(ammunitionService);
    }

    @Test
    void nullArgumentsAreRejected() {
        InputStream in = new ByteArrayInputStream(new byte[0]);
        PrintStream out = new PrintStream(new ByteArrayOutputStream());

        assertThrows(NullPointerException.class, () -> new ConsoleMenu(null,
                armory, ammunitionService, equipmentService, parser, in, out));
        assertThrows(NullPointerException.class, () -> new ConsoleMenu(knight,
                null, ammunitionService, equipmentService, parser, in, out));
        assertThrows(NullPointerException.class, () -> new ConsoleMenu(knight,
                armory, null, equipmentService, parser, in, out));
        assertThrows(NullPointerException.class, () -> new ConsoleMenu(knight,
                armory, ammunitionService, null, parser, in, out));
        assertThrows(NullPointerException.class, () -> new ConsoleMenu(knight,
                armory, ammunitionService, equipmentService, null, in, out));
        assertThrows(NullPointerException.class, () -> new ConsoleMenu(knight,
                armory, ammunitionService, equipmentService, parser, null,
                out));
        assertThrows(NullPointerException.class, () -> new ConsoleMenu(knight,
                armory, ammunitionService, equipmentService, parser, in,
                null));
    }

    private String run(String... lines) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        new ConsoleMenu(knight, armory, ammunitionService, equipmentService,
                parser, input(lines), out).run();

        return buffer.toString(StandardCharsets.UTF_8);
    }

    private static InputStream input(String... lines) {
        String text = String.join(NL, lines);
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }
}
