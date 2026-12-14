package mod.arrokoth.tacticalcards.fabric;

import mod.arrokoth.tacticalcards.client.TacticalCardsClient;
import net.fabricmc.api.ClientModInitializer;

public final class TacticalCardsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TacticalCardsClient.init();
    }
}
