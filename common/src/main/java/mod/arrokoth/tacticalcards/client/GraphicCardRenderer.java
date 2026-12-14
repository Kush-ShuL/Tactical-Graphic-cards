package mod.arrokoth.tacticalcards.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws a thrown card as its spinning item model. */
@MethodsReturnNonnullByDefault
public class GraphicCardRenderer<T extends Entity & ItemSupplier> extends EntityRenderer<T> {
    private static final double MIN_CAMERA_DISTANCE_SQUARED = 12.25D;
    private final ItemRenderer itemRenderer;

    public GraphicCardRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
        if (entity.tickCount < 2 && this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < MIN_CAMERA_DISTANCE_SQUARED) {
            return;
        }
        pose.pushPose();
        pose.translate(0, 0.75, 0);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.YP.rotationDegrees(entity.tickCount * 30 + 180.0F));
        this.itemRenderer.renderStatic(null, entity.getItem(), ItemDisplayContext.GROUND, false, pose, buffers, entity.level(), light, OverlayTexture.NO_OVERLAY, entity.getId());
        pose.popPose();
        super.render(entity, entityYaw, partialTicks, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
