package ua.oop.knight.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

import ua.oop.knight.exception.ConfigurationException;

public final class KnightConfig {

    public static final String KNIGHT_NAME_KEY = "knight.name";

    public static final String MAX_CARRY_WEIGHT_KEY = "knight.maxCarryWeight";

    public static final String AMMUNITION_FILE_KEY = "ammunition.file";

    public static final String ARMORY_FILE_KEY = "armory.file";

    private final String knightName;
    private final double maxCarryWeight;
    private final Path ammunitionFile;
    private final Path armoryFile;

    private KnightConfig(String knightName, double maxCarryWeight,
            Path ammunitionFile, Path armoryFile) {
        this.knightName = knightName;
        this.maxCarryWeight = maxCarryWeight;
        this.ammunitionFile = ammunitionFile;
        this.armoryFile = armoryFile;
    }

    public static KnightConfig load(Path configFile) {
        Objects.requireNonNull(configFile, "Config file must not be null");
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(configFile,
                StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new ConfigurationException(
                    "Cannot read configuration file " + configFile, e);
        }
        Path baseDirectory = configFile.toAbsolutePath().getParent();
        return fromProperties(properties, baseDirectory);
    }

    public static KnightConfig fromProperties(Properties properties,
            Path baseDirectory) {
        Objects.requireNonNull(properties, "Properties must not be null");
        Objects.requireNonNull(baseDirectory,
                "Base directory must not be null");
        String knightName = getRequired(properties, KNIGHT_NAME_KEY);
        double maxCarryWeight = parseWeight(
                getRequired(properties, MAX_CARRY_WEIGHT_KEY));
        Path ammunitionFile = baseDirectory.resolve(
                getRequired(properties, AMMUNITION_FILE_KEY));
        Path armoryFile = baseDirectory.resolve(
                getRequired(properties, ARMORY_FILE_KEY));
        return new KnightConfig(knightName, maxCarryWeight, ammunitionFile,
                armoryFile);
    }

    public String getKnightName() {
        return knightName;
    }

    public double getMaxCarryWeight() {
        return maxCarryWeight;
    }

    public Path getAmmunitionFile() {
        return ammunitionFile;
    }

    public Path getArmoryFile() {
        return armoryFile;
    }

    private static String getRequired(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException(
                    "Missing configuration parameter: " + key);
        }
        return value.trim();
    }

    private static double parseWeight(String value) {
        double weight;
        try {
            weight = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException(
                    "Invalid " + MAX_CARRY_WEIGHT_KEY + ": " + value, e);
        }
        if (!(weight > 0) || Double.isInfinite(weight)) {
            throw new ConfigurationException(
                    MAX_CARRY_WEIGHT_KEY + " must be a positive number: "
                    + value);
        }
        return weight;
    }
}
