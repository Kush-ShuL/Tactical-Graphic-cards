package mod.arrokoth.tacticalcards;

import mod.arrokoth.tacticalcards.config.CommonConfig;
import mod.arrokoth.tacticalcards.utils.RegistryHandler;
import mod.arrokoth.tacticalcards.utils.TradesRegistry;
import net.minecraft.resources.ResourceLocation;

public final class TacticalCards {
    public static final String MOD_ID = "tactical_cards";
    public static final String MOD_NAME = "Tactical Cards";

    private TacticalCards() {
    }

    public static void init() {
        CommonConfig.load();
        RegistryHandler.register();
        TradesRegistry.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
