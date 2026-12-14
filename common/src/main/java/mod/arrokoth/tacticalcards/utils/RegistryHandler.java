package mod.arrokoth.tacticalcards.utils;

import com.google.common.collect.ImmutableSet;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import mod.arrokoth.tacticalcards.TacticalCards;
import mod.arrokoth.tacticalcards.block.GraphicCardBlock;
import mod.arrokoth.tacticalcards.block.GraphicCardBoxBlock;
import mod.arrokoth.tacticalcards.block.GraphicCardDecoBlock;
import mod.arrokoth.tacticalcards.block.TradeTableBlock;
import mod.arrokoth.tacticalcards.entity.GraphicCardEntity;
import mod.arrokoth.tacticalcards.item.GraphicCardItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

public final class RegistryHandler {
    public static final Map<String, RegistrySupplier<Item>> ITEMS = new TreeMap<>();
    public static final Map<String, RegistrySupplier<Block>> BLOCKS = new TreeMap<>();

    private static final DeferredRegister<Block> BLOCKS_REGISTER = DeferredRegister.create(TacticalCards.MOD_ID, Registries.BLOCK);
    private static final DeferredRegister<Item> ITEMS_REGISTER = DeferredRegister.create(TacticalCards.MOD_ID, Registries.ITEM);
    private static final DeferredRegister<EntityType<?>> ENTITIES_REGISTER = DeferredRegister.create(TacticalCards.MOD_ID, Registries.ENTITY_TYPE);
    private static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(TacticalCards.MOD_ID, Registries.VILLAGER_PROFESSION);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(TacticalCards.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<Block> TRADE_TABLE_BLOCK = BLOCKS_REGISTER.register("trade_table", () -> new TradeTableBlock(BlockBehaviour.Properties.of().noOcclusion()));
    public static final RegistrySupplier<Item> TRADE_TABLE_ITEM = ITEMS_REGISTER.register("trade_table", () -> new BlockItem(TRADE_TABLE_BLOCK.get(), new Item.Properties()));

    public static final RegistrySupplier<EntityType<GraphicCardEntity>> CARD_ENTITY = ENTITIES_REGISTER.register("card",
            () -> EntityType.Builder.<GraphicCardEntity>of(GraphicCardEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).build("card"));

    /** The trade table's job site; registered by each loader, since Fabric needs its own helper for it. */
    public static final ResourceKey<PoiType> SELLER_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, TacticalCards.id("card_seller"));
    public static final RegistrySupplier<VillagerProfession> SELLER_PROFESSION = PROFESSIONS.register("card_seller", () -> new VillagerProfession("card_seller",
            holder -> holder.is(SELLER_POI),
            holder -> holder.is(SELLER_POI),
            ImmutableSet.of(),
            ImmutableSet.of(),
            SoundEvents.ANVIL_USE));

    private RegistryHandler() {
    }

    public static void register() {
        BLOCKS.put("trade_table", TRADE_TABLE_BLOCK);
        ITEMS.put("trade_table", TRADE_TABLE_ITEM);
        // NVIDIA
        registerCard("gt_610", 15, () -> new GraphicCardBlock(15,
                Block.box(4.0D, 5.0D, 14.0D, 12.0D, 11.0D, 16.0D),
                Block.box(4.0D, 5.0D, 0.0D, 12.0D, 11.0D, 2.0D),
                Block.box(14.0D, 5.0D, 4.0D, 16.0D, 11.0D, 12.0D),
                Block.box(0.0D, 5.0D, 4.0D, 2.0D, 11.0D, 12.0D),
                Block.box(4.0D, 0.0D, 5.0D, 12.0D, 2.0D, 11.0D),
                Block.box(5.0D, 0.0D, 4.0D, 11.0D, 2.0D, 12.0D),
                Block.box(4.0D, 14.0D, 5.0D, 12.0D, 16.0D, 11.0D),
                Block.box(5.0D, 14.0D, 4.0D, 11.0D, 16.0D, 12.0D)));
        registerCard("gtx_590", 20);
        registerCard("gtx_690", 30);
        registerCard("titan_z", 40);
        registerCard("rtx_3090", 50);
        registerCard("rtx_4090", 55);
        registerCard("rtx_4099", 60);
        // AMD
        registerCard("r9_295_x2", 30);
        registerCard("hd_3870", 40);

        TABS.register("main", () -> CreativeTabRegistry.create(builder -> builder
                .title(Component.translatable("itemGroup.tactical_cards"))
                .icon(() -> ITEMS.get("gtx_690").get().getDefaultInstance())
                .displayItems((params, output) -> ITEMS.forEach((id, item) -> {
                    if (!id.endsWith("_deco")) output.accept(item.get());
                }))));

        // Blocks must exist before the items that place them.
        BLOCKS_REGISTER.register();
        ITEMS_REGISTER.register();
        ENTITIES_REGISTER.register();
        PROFESSIONS.register();
        TABS.register();
    }

    /** Every facing of the trade table counts as the card seller's job site. */
    public static Set<BlockState> sellerPoiStates() {
        return ImmutableSet.copyOf(TRADE_TABLE_BLOCK.get().getStateDefinition().getPossibleStates());
    }

    private static void registerCard(String id, float damage) {
        registerCard(id, damage, () -> new GraphicCardBlock(damage));
    }

    /** Registers a card with its boxed version and its decoration block. */
    private static void registerCard(String id, float damage, Supplier<GraphicCardBlock> block) {
        BLOCKS.put(id, BLOCKS_REGISTER.register(id, block::get));
        ITEMS.put(id, ITEMS_REGISTER.register(id, () -> new GraphicCardItem(BLOCKS.get(id).get(), damage)));
        BLOCKS.put(id + "_box", BLOCKS_REGISTER.register(id + "_box", () -> new GraphicCardBoxBlock((GraphicCardBlock) BLOCKS.get(id).get())));
        ITEMS.put(id + "_box", ITEMS_REGISTER.register(id + "_box", () -> new BlockItem(BLOCKS.get(id + "_box").get(), new Item.Properties().rarity(Rarity.RARE))));
        BLOCKS.put(id + "_deco", BLOCKS_REGISTER.register(id + "_deco", () -> new GraphicCardDecoBlock(BlockBehaviour.Properties.of().sound(SoundType.STONE))));
        ITEMS.put(id + "_deco", ITEMS_REGISTER.register(id + "_deco", () -> new BlockItem(BLOCKS.get(id + "_deco").get(), new Item.Properties())));
    }

    public static GraphicCardItem getCard(String id) {
        return (GraphicCardItem) ITEMS.get(id).get();
    }

    public static Item getCardWithBox(String id) {
        return ITEMS.get(id + "_box").get();
    }
}
