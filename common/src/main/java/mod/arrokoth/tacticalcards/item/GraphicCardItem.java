package mod.arrokoth.tacticalcards.item;

import mod.arrokoth.tacticalcards.config.CommonConfig;
import mod.arrokoth.tacticalcards.entity.GraphicCardEntity;
import mod.arrokoth.tacticalcards.level.CardExplosion;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@MethodsReturnNonnullByDefault
public class GraphicCardItem extends BlockItem {
    public final float damage;

    public GraphicCardItem(Block block, float damage) {
        super(block, new Properties().durability((int) (damage * 4)).rarity(Rarity.RARE));
        this.damage = damage;
    }

    /** Mines like a pickaxe, slowing down as the card wears out. */
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE)) return 1.0F;
        float health = (float) (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
        return 16.0F * Math.max(0.5F + Math.min(health, 0.5F), 0.7F);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE) && !state.is(Tiers.NETHERITE.getIncorrectBlocksForDrops());
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(2, attacker, EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
            // The card blows up once it wears out.
            if (stack.isEmpty()) explode(level, Vec3.atCenterOf(pos));
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            GraphicCardEntity card = new GraphicCardEntity(level, player, player.getLookAngle(), new ItemStack(this), this.damage);
            card.setPos(player.getEyePosition());
            level.addFreshEntity(card);
            player.getCooldowns().addCooldown(this, 20);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    protected void explode(Level level, Vec3 pos) {
        boolean breakTerrain = CommonConfig.destroysTerrain && CardExplosion.mobGriefing(level);
        CardExplosion.explode(level, pos, this.damage, breakTerrain, CommonConfig.causesFire);
    }
}
