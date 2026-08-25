package dev.matt.capslock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CapslockConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("capslock.json");

    private boolean enabled = true;
    private Mode mode = Mode.PRESERVE;
    private Map<String, String> nameMap = new LinkedHashMap<>();

    public static CapslockConfig load() {
        if (Files.notExists(CONFIG_PATH)) {
            return new CapslockConfig();
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            CapslockConfig config = GSON.fromJson(reader, CapslockConfig.class);
            return config == null ? new CapslockConfig() : config;
        } catch (IOException | JsonParseException exception) {
            return new CapslockConfig();
        }
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Mode mode() {
        return mode == null ? Mode.PRESERVE : mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public Map<String, String> nameMap() {
        if (nameMap == null) {
            nameMap = new LinkedHashMap<>();
        }

        return nameMap;
    }

    public void putNameMapping(String name, String customName) {
        nameMap().put(name, customName);
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Failed to save CAPSlock config", exception);
        }
    }

    public enum Mode {
        PRESERVE,
        LOWER
    }
}
