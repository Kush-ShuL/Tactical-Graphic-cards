package mod.arrokoth.tacticalcards.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

@MethodsReturnNonnullByDefault
public class GraphicCardBoxBlock extends FaceAttachedHorizontalDirectionalBlock {
    protected static final VoxelShape NORTH_AABB = Block.box(1.0D, 4.0D, 12.5D, 15.0D, 12.0D, 16.0D);
    protected static final VoxelShape SOUTH_AABB = Block.box(1.0D, 4.0D, 0.0D, 15.0D, 12.0D, 3.5D);
    protected static final VoxelShape WEST_AABB = Block.box(12.5D, 4.0D, 1.0D, 16.0D, 12.0D, 15.0D);
    protected static final VoxelShape EAST_AABB = Block.box(0.0D, 4.0D, 1.0D, 3.5D, 12.0D, 15.0D);
    protected static final VoxelShape UP_AABB_Z = Block.box(1.0D, 0.0D, 4.0D, 15.0D, 3.5D, 12.0D);
    protected static final VoxelShape UP_AABB_X = Block.box(4.0D, 0.0D, 1.0D, 12.0D, 3.5D, 15.0D);
    protected static final VoxelShape DOWN_AABB_Z = Block.box(1.0D, 12.5D, 4.0D, 15.0D, 16.0D, 12.0D);
    protected static final VoxelShape DOWN_AABB_X = Block.box(4.0D, 12.5D, 1.0D, 12.0D, 16.0D, 15.0D);

    protected final GraphicCardBlock card;
    private final MapCodec<GraphicCardBoxBlock> codec = MapCodec.unit(this);

    public GraphicCardBoxBlock(GraphicCardBlock card) {
        super(Properties.of().sound(SoundType.WOOL).mapColor(MapColor.CLAY));
        this.card = card;
    }

    @Override
    protected MapCodec<GraphicCardBoxBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACE, FACING);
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
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(this.asItem().getDefaultInstance());
    }

    /** Unboxing: one in five cards comes out already worn. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        level.playSound(player, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1f, 1f);
        if (!level.isClientSide) {
            int damage = level.getRandom().nextInt(10) <= 1
                    ? Math.max((int) (card.damage * 4) - level.getRandom().nextInt((int) card.damage) * 2, 2)
                    : 0;
            level.setBlockAndUpdate(pos, card.defaultBlockState()
                    .setValue(FACE, state.getValue(FACE))
                    .setValue(FACING, state.getValue(FACING))
                    .setValue(GraphicCardBlock.ITEM_DAMAGE, Math.min(damage, GraphicCardBlock.MAX_ITEM_DAMAGE)));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
