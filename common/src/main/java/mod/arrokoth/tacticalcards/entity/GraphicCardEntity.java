package mod.arrokoth.tacticalcards.entity;

import mod.arrokoth.tacticalcards.config.CommonConfig;
import mod.arrokoth.tacticalcards.level.CardExplosion;
import mod.arrokoth.tacticalcards.utils.RegistryHandler;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@MethodsReturnNonnullByDefault
public class GraphicCardEntity extends Fireball {
    private static final double FALL_ACCELERATION = 0.03D;
    protected float damage;

    public GraphicCardEntity(EntityType<? extends GraphicCardEntity> entityType, Level level) {
        super(entityType, level);
        this.damage = 0;
    }

    public GraphicCardEntity(Level level, LivingEntity owner, Vec3 direction, ItemStack item, float damage) {
        super(RegistryHandler.CARD_ENTITY.get(), owner, direction, level);
        this.setItem(item);
        // Half the push of a regular fireball.
        this.accelerationPower *= 0.5;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
        this.damage = damage;
    }

    @Override
    public void tick() {
        super.tick();
        double fall = FALL_ACCELERATION * (this.tickCount / 2.0D);
        this.setPos(this.getX(), this.getY() - fall, this.getZ());
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide) return;
        boolean breakTerrain = CommonConfig.destroysTerrain && CardExplosion.mobGriefing(this.level());
        CardExplosion.explode(this.level(), result.getLocation(), this.damage, breakTerrain, CommonConfig.causesFire);
        this.discard();
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("card_dmg", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("card_dmg");
    }
}
