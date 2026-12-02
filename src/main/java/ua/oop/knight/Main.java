package ua.oop.knight;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;

import ua.oop.knight.config.KnightConfig;
import ua.oop.knight.exception.KnightException;
import ua.oop.knight.model.Armory;
import ua.oop.knight.model.Knight;
import ua.oop.knight.repository.AmmunitionParser;
import ua.oop.knight.repository.CsvAmmunitionRepository;
import ua.oop.knight.service.AmmunitionService;
import ua.oop.knight.service.EquipmentService;
import ua.oop.knight.ui.ConsoleMenu;

public final class Main {

    static final Path DEFAULT_CONFIG = Paths.get("config", "knight.properties");

    private Main() {
    }

    public static void main(String[] args) {
        run(args, System.in, System.out);
    }

    static void run(String[] args, InputStream in, PrintStream out) {
        Path configFile = (args.length > 0) ? Paths.get(args[0])
                : DEFAULT_CONFIG;
        try {
            KnightConfig config = KnightConfig.load(configFile);
            AmmunitionParser parser = new AmmunitionParser();
            Knight knight = new Knight(config.getKnightName(),
                    config.getMaxCarryWeight());
            EquipmentService equipmentService = new EquipmentService(
                    new CsvAmmunitionRepository(config.getAmmunitionFile(),
                            parser));
            equipmentService.equip(knight);
            Armory armory = new Armory(new CsvAmmunitionRepository(
                    config.getArmoryFile(), parser).findAll());
            new ConsoleMenu(knight, armory, new AmmunitionService(),
                    equipmentService, parser, in, out).run();
        } catch (KnightException e) {
            out.println("Error: " + e.getMessage());
        }
    }
}
