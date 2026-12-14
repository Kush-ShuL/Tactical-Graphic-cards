package mod.arrokoth.tacticalcards.fabric;

import mod.arrokoth.tacticalcards.TacticalCards;
import mod.arrokoth.tacticalcards.utils.RegistryHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;

public final class TacticalCardsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        TacticalCards.init();
        PointOfInterestHelper.register(RegistryHandler.SELLER_POI.location(), 1, 1, RegistryHandler.sellerPoiStates());
    }
}
