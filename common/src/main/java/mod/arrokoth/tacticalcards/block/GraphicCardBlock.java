package mod.arrokoth.tacticalcards.block;

import com.mojang.serialization.MapCodec;
import mod.arrokoth.tacticalcards.level.CardExplosion;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@MethodsReturnNonnullByDefault
public class GraphicCardBlock extends FaceAttachedHorizontalDirectionalBlock {
    /** Highest card damage is 60, so durability tops out at 60 * 4. */
    public static final int MAX_ITEM_DAMAGE = 240;
    public static final IntegerProperty ITEM_DAMAGE = IntegerProperty.create("damage", 0, MAX_ITEM_DAMAGE);

    public final float damage;
    private final MapCodec<GraphicCardBlock> codec = MapCodec.unit(this);
    protected final VoxelShape NORTH_AABB;
    protected final VoxelShape SOUTH_AABB;
    protected final VoxelShape WEST_AABB;
    protected final VoxelShape EAST_AABB;
    protected final VoxelShape UP_AABB_Z;
    protected final VoxelShape UP_AABB_X;
    protected final VoxelShape DOWN_AABB_Z;
    protected final VoxelShape DOWN_AABB_X;

    public GraphicCardBlock(float damage) {
        this(damage,
                Block.box(1.0D, 5.0D, 14.0D, 15.0D, 11.0D, 16.0D),
                Block.box(1.0D, 5.0D, 0.0D, 15.0D, 11.0D, 2.0D),
                Block.box(14.0D, 5.0D, 1.0D, 16.0D, 11.0D, 15.0D),
                Block.box(0.0D, 5.0D, 1.0D, 2.0D, 11.0D, 15.0D),
                Block.box(1.0D, 0.0D, 5.0D, 15.0D, 2.0D, 11.0D),
                Block.box(5.0D, 0.0D, 1.0D, 11.0D, 2.0D, 15.0D),
                Block.box(1.0D, 14.0D, 5.0D, 15.0D, 16.0D, 11.0D),
                Block.box(5.0D, 14.0D, 1.0D, 11.0D, 16.0D, 15.0D));
    }

    public GraphicCardBlock(float damage, VoxelShape NORTH_AABB, VoxelShape SOUTH_AABB, VoxelShape WEST_AABB, VoxelShape EAST_AABB, VoxelShape UP_AABB_Z, VoxelShape UP_AABB_X, VoxelShape DOWN_AABB_Z, VoxelShape DOWN_AABB_X) {
        super(Properties.of().mapColor(MapColor.CLAY).pushReaction(PushReaction.DESTROY));
        this.damage = damage;
        this.NORTH_AABB = NORTH_AABB;
        this.SOUTH_AABB = SOUTH_AABB;
        this.WEST_AABB = WEST_AABB;
        this.EAST_AABB = EAST_AABB;
        this.UP_AABB_Z = UP_AABB_Z;
        this.UP_AABB_X = UP_AABB_X;
        this.DOWN_AABB_Z = DOWN_AABB_Z;
        this.DOWN_AABB_X = DOWN_AABB_X;
    }

    @Override
    protected MapCodec<GraphicCardBlock> codec() {
        return codec;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null) return null;
        return state.setValue(ITEM_DAMAGE, Math.min(context.getItemInHand().getDamageValue(), MAX_ITEM_DAMAGE));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) {
            level.removeBlock(pos, false);
            explode(level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) {
            level.removeBlock(pos, false);
            explode(level, pos);
        }
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        explode(level, pos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    /** Picked up by NeoForge so redstone dust connects to the card; unused on Fabric. */
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        return true;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack stack = new ItemStack(this);
        stack.setDamageValue(state.getValue(ITEM_DAMAGE));
        return List.of(stack);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACE, FACING, ITEM_DAMAGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        boolean alongX = state.getValue(FACING).getAxis() == Direction.Axis.X;
        return switch (state.getValue(FACE)) {
            case FLOOR -> alongX ? UP_AABB_X : UP_AABB_Z;
            case CEILING -> alongX ? DOWN_AABB_X : DOWN_AABB_Z;
            case WALL -> switch (state.getValue(FACING)) {
                case EAST -> EAST_AABB;
                case WEST -> WEST_AABB;
                case SOUTH -> SOUTH_AABB;
                default -> NORTH_AABB;
            };
        };
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    protected void explode(Level level, BlockPos pos) {
        CardExplosion.explode(level, Vec3.atCenterOf(pos), this.damage, CardExplosion.mobGriefing(level), true);
    }
}
