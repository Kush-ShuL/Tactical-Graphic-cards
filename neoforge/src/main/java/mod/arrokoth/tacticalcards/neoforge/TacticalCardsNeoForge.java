package mod.arrokoth.tacticalcards.neoforge;

import mod.arrokoth.tacticalcards.TacticalCards;
import mod.arrokoth.tacticalcards.client.TacticalCardsClient;
import mod.arrokoth.tacticalcards.utils.RegistryHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TacticalCards.MOD_ID)
public final class TacticalCardsNeoForge {
    private static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, TacticalCards.MOD_ID);

    public TacticalCardsNeoForge(IEventBus modBus) {
        TacticalCards.init();
        POI_TYPES.register(RegistryHandler.SELLER_POI.location().getPath(), () -> new PoiType(RegistryHandler.sellerPoiStates(), 1, 1));
        POI_TYPES.register(modBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TacticalCardsClient.init();
        }
    }
}
