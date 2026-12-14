package mod.arrokoth.tacticalcards.client;

import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import mod.arrokoth.tacticalcards.utils.RegistryHandler;

public final class TacticalCardsClient {
    private TacticalCardsClient() {
    }

    public static void init() {
        EntityRendererRegistry.register(RegistryHandler.CARD_ENTITY, GraphicCardRenderer::new);
    }
}
