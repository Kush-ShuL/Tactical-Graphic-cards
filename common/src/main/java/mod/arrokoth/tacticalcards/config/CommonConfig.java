package mod.arrokoth.tacticalcards.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.architectury.platform.Platform;
import mod.arrokoth.tacticalcards.TacticalCards;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Stored in config/tactical_cards.json.
 */
public final class CommonConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(TacticalCards.MOD_NAME);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Whether explosions of thrown or broken cards break the terrain. */
    public static boolean destroysTerrain = false;
    /** Whether explosions of thrown or broken cards set nearby blocks on fire. */
    public static boolean causesFire = true;

    private CommonConfig() {
    }

    public static void load() {
        Path file = Platform.getConfigFolder().resolve(TacticalCards.MOD_ID + ".json");
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json != null) {
                    if (json.has("destroysTerrain")) destroysTerrain = json.get("destroysTerrain").getAsBoolean();
                    if (json.has("causesFire")) causesFire = json.get("causesFire").getAsBoolean();
                }
            } catch (Exception e) {
                LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        save(file);
    }

    private static void save(Path file) {
        JsonObject json = new JsonObject();
        json.addProperty("destroysTerrain", destroysTerrain);
        json.addProperty("causesFire", causesFire);
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(json, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", file, e);
        }
    }
}
