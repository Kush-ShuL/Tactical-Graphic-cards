package mod.arrokoth.tacticalcards.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@MethodsReturnNonnullByDefault
public class TradeTableBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<TradeTableBlock> CODEC = simpleCodec(TradeTableBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0.0D, 11.0D, 0.0D, 16.0D, 16.0D, 16.0D),
            Block.box(1.5D, 0.0D, 1.5D, 14.5D, 11.0D, 14.5D));

    public TradeTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TradeTableBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return super.canSurvive(state, level, pos) && !(level.getBlockState(pos.below()).getBlock() instanceof TradeTableBlock);
    }
}
