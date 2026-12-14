package mod.arrokoth.tacticalcards.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class CardExplosion {
    private CardExplosion() {
    }

    public static boolean mobGriefing(Level level) {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /**
     * Blows up a card of the given damage at {@code center}, then scatters fire around it.
     */
    public static void explode(Level level, Vec3 center, float damage, boolean breakTerrain, boolean causesFire) {
        if (level.isClientSide) return;
        level.explode(null, center.x, center.y, center.z, (float) Math.pow(damage / 3, 1.25), breakTerrain,
                breakTerrain ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        if (causesFire) spreadFire(level, center, damage);
    }

    private static void spreadFire(Level level, Vec3 center, float damage) {
        float radius = damage / 2;
        BlockPos from = BlockPos.containing(center.x - radius, center.y - radius, center.z - radius);
        BlockPos to = BlockPos.containing(center.x + radius, center.y + radius, center.z + radius);
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            double distance = Math.sqrt(pos.distToLowCornerSqr(center.x, center.y, center.z));
            if (distance > radius) continue;
            BlockState state = level.getBlockState(pos);
            if (!level.getBlockState(pos.below()).isSolid() || state.isSolid() || state.liquid()) continue;
            if (distance == 0 || level.getRandom().nextInt((int) (damage + distance * 2)) <= damage - distance) {
                level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
            }
        }
    }
}
