package mod.arrokoth.tacticalcards.utils;

import dev.architectury.registry.level.entity.trade.TradeRegistry;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/** What the card seller sells at each villager level. */
public final class TradesRegistry {
    private TradesRegistry() {
    }

    public static void register() {
        RegistryHandler.SELLER_PROFESSION.listen(profession -> {
            TradeRegistry.registerVillagerTrade(profession, 1, sell("gt_610", 30));
            TradeRegistry.registerVillagerTrade(profession, 2, sell("gtx_590", 28), sell("gtx_690", 28));
            TradeRegistry.registerVillagerTrade(profession, 3, sell("r9_295_x2", 24));
            TradeRegistry.registerVillagerTrade(profession, 4, sell("hd_3870", 24), sell("titan_z", 20));
            TradeRegistry.registerVillagerTrade(profession, 5, sell("rtx_3090", 18), sell("rtx_4090", 18), sell("rtx_4099", 14));
        });
    }

    /** A boxed card for emeralds, priced from the card's damage give or take four. */
    private static VillagerTrades.ItemListing sell(String card, int maxUses) {
        return (trader, random) -> {
            int price = (int) (RegistryHandler.getCard(card).damage / 1.5F);
            int emeralds = price - 4 + random.nextInt(8);
            return new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), new ItemStack(RegistryHandler.getCardWithBox(card)), maxUses, 5, 0.05F);
        };
    }
}
