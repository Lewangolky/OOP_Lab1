package ua.oop.knight.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

import ua.oop.knight.exception.KnightException;
import ua.oop.knight.model.Armory;
import ua.oop.knight.model.Knight;
import ua.oop.knight.model.ammunition.Ammunition;
import ua.oop.knight.repository.AmmunitionParser;
import ua.oop.knight.service.AmmunitionService;
import ua.oop.knight.service.EquipmentService;

public class ConsoleMenu {

    public static final String SHOW_EQUIPMENT = "1";
    public static final String SHOW_ARMORY = "2";
    public static final String EQUIP = "3";
    public static final String UNEQUIP = "4";
    public static final String ADD_TO_ARMORY = "5";
    public static final String REMOVE_FROM_ARMORY = "6";
    public static final String SORT_BY_WEIGHT = "7";
    public static final String FIND_BY_PRICE = "8";
    public static final String EXIT = "0";

    private static final String MENU = String.join(System.lineSeparator(),
            "",
            SHOW_EQUIPMENT + " - Show equipment and total cost",
            SHOW_ARMORY + " - Show armory",
            EQUIP + " - Equip item from armory",
            UNEQUIP + " - Take off item",
            ADD_TO_ARMORY + " - Add new item to armory",
            REMOVE_FROM_ARMORY + " - Remove item from armory",
            SORT_BY_WEIGHT + " - Sort ammunition by weight",
            FIND_BY_PRICE + " - Find ammunition by price range",
            EXIT + " - Exit");

    private static final String RECORD_HELP = String.join(
            System.lineSeparator(),
            "Enter item as type;name;weight;price;...  e.g.",
            "  HELMET;Sallet;2.1;90;STEEL;30;true",
            "  CUIRASS|GAUNTLETS|GREAVES;name;weight;price;material;"
                    + "protection",
            "  SHIELD;name;weight;price;material;protection;blockChance",
            "  SWORD;name;weight;price;damage;bladeLength",
            "  MACE;name;weight;price;damage;spiked",
            "  DAGGER;name;weight;price;damage");

    private final Knight knight;
    private final Armory armory;
    private final AmmunitionService ammunitionService;
    private final EquipmentService equipmentService;
    private final AmmunitionParser parser;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleMenu(Knight knight, Armory armory,
            AmmunitionService ammunitionService,
            EquipmentService equipmentService, AmmunitionParser parser,
            InputStream in, PrintStream out) {
        this.knight = Objects.requireNonNull(knight,
                "Knight must not be null");
        this.armory = Objects.requireNonNull(armory,
                "Armory must not be null");
        this.ammunitionService = Objects.requireNonNull(ammunitionService,
                "Ammunition service must not be null");
        this.equipmentService = Objects.requireNonNull(equipmentService,
                "Equipment service must not be null");
        this.parser = Objects.requireNonNull(parser,
                "Parser must not be null");
        this.scanner = new Scanner(Objects.requireNonNull(in,
                "Input must not be null"));
        this.out = Objects.requireNonNull(out, "Output must not be null");
    }

    public void run() {
        out.println("Knight: " + knight);
        boolean running = true;
        while (running) {
            out.println(MENU);
            out.print("> ");
            String choice = readLine();
            running = (choice != null) && handle(choice.trim());
        }
    }

    private boolean handle(String choice) {
        try {
            switch (choice) {
            case SHOW_EQUIPMENT:
                showEquipment();
                break;
            case SHOW_ARMORY:
                showArmory();
                break;
            case EQUIP:
                equipFromArmory();
                break;
            case UNEQUIP:
                unequip();
                break;
            case ADD_TO_ARMORY:
                addToArmory();
                break;
            case REMOVE_FROM_ARMORY:
                removeFromArmory();
                break;
            case SORT_BY_WEIGHT:
                showSortedByWeight();
                break;
            case FIND_BY_PRICE:
                findByPriceRange();
                break;
            case EXIT:
                out.println("Farewell!");
                return false;
            default:
                out.println("Unknown option: " + choice);
            }
        } catch (IllegalArgumentException | KnightException e) {
            out.println("Error: " + e.getMessage());
        }
        return true;
    }

    private void showEquipment() {
        List<Ammunition> items = knight.getAmmunition();
        out.println("Equipment of " + knight.getName() + ":");
        for (Ammunition item : items) {
            out.printf("  %-10s %s%n",
                    item.getSlot().getDisplayName() + ":", item);
        }
        out.printf(Locale.ROOT, "Total weight: %.2f of %.2f kg%n",
                knight.getTotalWeight(), knight.getMaxCarryWeight());
        out.printf(Locale.ROOT, "Total cost: %.2f gold%n",
                ammunitionService.calculateTotalCost(items));
    }

    private void showArmory() {
        out.println("Armory:");
        printNumbered(armory.getItems());
    }

    private void equipFromArmory() {
        showArmory();
        Integer number = readNumber("Item number: ", armory.size());
        if (number == null) {
            return;
        }
        Ammunition item = armory.get(number - 1);
        Optional<Ammunition> replaced = equipmentService.equipFromArmory(
                knight, armory, number - 1);
        out.println(knight.getName() + " put on " + item.getName());
        replaced.ifPresent(old -> out.println(old.getName()
                + " returned to the armory"));
    }

    private void unequip() {
        List<Ammunition> worn = knight.getAmmunition();
        out.println("Worn ammunition:");
        printNumbered(worn);
        Integer number = readNumber("Item number: ", worn.size());
        if (number == null) {
            return;
        }
        Ammunition item = worn.get(number - 1);
        equipmentService.unequipToArmory(knight, armory, item.getSlot());
        out.println(item.getName() + " returned to the armory");
    }

    private void addToArmory() {
        out.println(RECORD_HELP);
        out.print("Item: ");
        String record = readLine();
        if (record == null) {
            return;
        }
        Ammunition item = parser.parse(record.trim());
        armory.add(item);
        out.println("Added to the armory: " + item.getName());
    }

    private void removeFromArmory() {
        showArmory();
        Integer number = readNumber("Item number: ", armory.size());
        if (number == null) {
            return;
        }
        Ammunition removed = armory.remove(number - 1);
        out.println("Removed from the armory: " + removed.getName());
    }

    private void showSortedByWeight() {
        out.println("Ammunition from the lightest to the heaviest:");
        printItems(ammunitionService.sortByWeight(knight.getAmmunition()));
    }

    private void findByPriceRange() {
        BigDecimal minPrice = readPrice("Min price: ");
        if (minPrice == null) {
            return;
        }
        BigDecimal maxPrice = readPrice("Max price: ");
        if (maxPrice == null) {
            return;
        }
        List<Ammunition> found = ammunitionService.findByPriceRange(
                knight.getAmmunition(), minPrice, maxPrice);
        out.println("Ammunition priced from " + minPrice + " to "
                + maxPrice + ":");
        printItems(found);
    }

    private Integer readNumber(String prompt, int count) {
        if (count == 0) {
            return null;
        }
        out.print(prompt);
        String line = readLine();
        if (line == null) {
            return null;
        }
        try {
            int number = Integer.parseInt(line.trim());
            if (number >= 1 && number <= count) {
                return number;
            }
        } catch (NumberFormatException e) {
            // reported below together with out-of-range numbers
        }
        out.println("Invalid number: " + line.trim());
        return null;
    }

    private BigDecimal readPrice(String prompt) {
        out.print(prompt);
        String line = readLine();
        if (line == null) {
            return null;
        }
        try {
            return new BigDecimal(line.trim());
        } catch (NumberFormatException e) {
            out.println("Invalid price: " + line.trim());
            return null;
        }
    }

    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    private void printNumbered(List<Ammunition> items) {
        if (items.isEmpty()) {
            out.println("  empty");
        }
        for (int i = 0; i < items.size(); i++) {
            out.printf("  %2d. %s%n", i + 1, items.get(i));
        }
    }

    private void printItems(List<Ammunition> items) {
        if (items.isEmpty()) {
            out.println("  nothing found");
        }
        for (Ammunition item : items) {
            out.println("  " + item);
        }
    }
}
