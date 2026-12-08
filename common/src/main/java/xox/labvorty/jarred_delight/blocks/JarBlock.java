package xox.labvorty.jarred_delight.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;
import xox.labvorty.jarred_delight.data.jar.JarBottleHandler;
import xox.labvorty.jarred_delight.init.JarredDelightBlockEntities;
import xox.labvorty.jarred_delight.init.JarredDelightSoundEvents;

public class JarBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty SEALED = BooleanProperty.create("sealed");

    public JarBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                this.getStateDefinition().any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(WATERLOGGED, false)
                        .setValue(SEALED, false)
        );
    }

    @Override
    protected int getLightBlock(
            @NotNull BlockState blockState,
            @NotNull BlockGetter blockGetter,
            @NotNull BlockPos blockPos
    ) {
        return 0;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos, @NotNull Player player, @NotNull BlockHitResult blockHitResult) {
        if (player.isShiftKeyDown()) {
            return toggleSealed(blockState, level, blockPos);
        }

        if (blockState.getValue(SEALED)) {
            notifySealed(level, player);
            return InteractionResult.FAIL;
        }

        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (!(blockEntity instanceof JarBlockEntity jarBlockEntity) || jarBlockEntity.hasNoItems()) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            ItemStack extracted = jarBlockEntity.extractLastItem();
            if (!extracted.isEmpty()) {
                tryInsertOrDrop(player, extracted);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(
            @NotNull ItemStack itemStack,
            @NotNull BlockState blockState,
            @NotNull Level level,
            @NotNull BlockPos blockPos,
            @NotNull Player player,
            @NotNull InteractionHand interactionHand,
            @NotNull BlockHitResult blockHitResult
    ) {
        if (player.isShiftKeyDown()) {
            return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        }

        if (blockState.getValue(SEALED)) {
            notifySealed(level, player);
            return ItemInteractionResult.FAIL;
        }

        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (!(blockEntity instanceof JarBlockEntity jarBlockEntity)) {
            return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        }

        if (JarBottleHandler.tryHandle(itemStack, level, blockPos, player, jarBlockEntity)) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (JarredDelightMod.getPlatform().interactWithFluid(player, interactionHand, level, blockPos, blockHitResult.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (itemStack.isEmpty()) {
            return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        }

        ItemStack simulatedRemainder = jarBlockEntity.insertItem(itemStack.copy(), true);
        if (simulatedRemainder.getCount() == itemStack.getCount()) {
            return ItemInteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            ItemStack remainder = jarBlockEntity.insertItem(itemStack.copy(), false);
            itemStack.setCount(remainder.getCount());
        }

        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected @NotNull VoxelShape getShape(
            @NotNull BlockState blockState,
            @NotNull BlockGetter blockGetter,
            @NotNull BlockPos blockPos,
            @NotNull CollisionContext collisionContext
    ) {
        return box(3, 0, 3, 13, 14, 13);
    }

    @Override
    protected @NotNull VoxelShape getCollisionShape(
            @NotNull BlockState blockState,
            @NotNull BlockGetter blockGetter,
            @NotNull BlockPos blockPos,
            @NotNull CollisionContext collisionContext
    ) {
        return box(3, 0, 3, 13, 14, 13);
    }

    private InteractionResult toggleSealed(BlockState blockState, Level level, BlockPos blockPos) {
        if (!level.isClientSide) {
            boolean sealed = !blockState.getValue(SEALED);

            level.setBlock(
                    blockPos,
                    blockState.setValue(SEALED, sealed),
                    Block.UPDATE_CLIENTS
            );

            if (level.getBlockEntity(blockPos) instanceof JarBlockEntity jar) {
                jar.setTicksSealed(0);
            }

            level.playSound(
                    null,
                    blockPos,
                    sealed ? JarredDelightSoundEvents.JAR_OPEN.get() : JarredDelightSoundEvents.JAR_CLOSE.get(),
                    SoundSource.BLOCKS,
                    0.8F,
                    sealed ? 0.8F : 1.2F
            );
        }

        return InteractionResult.SUCCESS;
    }

    private void notifySealed(Level level, Player player) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.apicius.jar.sealed"), true);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, WATERLOGGED, SEALED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        FluidState fluid = blockPlaceContext.getLevel().getFluidState(blockPlaceContext.getClickedPos());
        boolean hasStoredData = blockPlaceContext.getItemInHand().has(DataComponents.BLOCK_ENTITY_DATA);
        return this.defaultBlockState()
                .setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER)
                .setValue(SEALED, hasStoredData);
    }

    @Override
    public @NotNull FluidState getFluidState(BlockState blockState) {
        return blockState.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(blockState);
    }

    @Override
    public @NotNull BlockState updateShape(
            @NotNull BlockState blockState,
            @NotNull Direction direction,
            @NotNull BlockState blockStateFacing,
            @NotNull LevelAccessor levelAccessor,
            @NotNull BlockPos blockPos,
            @NotNull BlockPos blockPosFacing
    ) {
        if (blockState.getValue(WATERLOGGED)) {
            levelAccessor.scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickDelay(levelAccessor));
        }

        return super.updateShape(blockState, direction, blockStateFacing, levelAccessor, blockPos, blockPosFacing);
    }

    @Override
    protected @NotNull MapCodec<JarBlock> codec() {
        return simpleCodec(JarBlock::new);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new JarBlockEntity(blockPos, blockState);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState blockState) {
        return RenderShape.MODEL;
    }

    @Override
    public <A extends BlockEntity> @Nullable BlockEntityTicker<A> getTicker(
            @NotNull Level level,
            @NotNull BlockState state,
            @NotNull BlockEntityType<A> blockEntityType
    ) {
        return state.getValue(SEALED)
                ? createTickerHelper(
                    blockEntityType,
                    JarredDelightBlockEntities.JAR.get(),
                    JarBlockEntity::tick
                ) : null;
    }

    private static void tryInsertOrDrop(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;

        ItemStack stackCopy = stack.copy();
        int totalCountBefore = player.getInventory().items.stream()
                .filter(s -> !s.isEmpty())
                .mapToInt(ItemStack::getCount)
                .sum();

        if (!player.getInventory().add(stackCopy)) {
            player.drop(stack, false);
        } else {
            int totalCountAfter = player.getInventory().items.stream()
                    .filter(s -> !s.isEmpty())
                    .mapToInt(ItemStack::getCount)
                    .sum();

            if (totalCountBefore == totalCountAfter) {
                player.drop(stack, false);
            }
        }
    }
}