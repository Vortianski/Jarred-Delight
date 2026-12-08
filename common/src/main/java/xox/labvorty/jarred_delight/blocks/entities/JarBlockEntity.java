package xox.labvorty.jarred_delight.blocks.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.blocks.JarBlock;
import xox.labvorty.jarred_delight.data.jar.FluidContent;
import xox.labvorty.jarred_delight.data.jar.JarInventory;
import xox.labvorty.jarred_delight.data.jar.JarTank;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;
import xox.labvorty.jarred_delight.data.recipe.JarRecipeInput;
import xox.labvorty.jarred_delight.init.JarredDelightBlockEntities;
import xox.labvorty.jarred_delight.init.JarredDelightRecipeTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JarBlockEntity extends BlockEntity implements Clearable {
    public static final int SLOT_COUNT = 5;
    private int ticksSealed = 0;
    private final JarInventory inventory;
    private final JarTank tank;

    public JarBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(JarredDelightBlockEntities.JAR.get(), blockPos, blockState);
        inventory = new JarInventory(SLOT_COUNT, this::syncToClients);
        tank = new JarTank(JarTank.CAPACITY, this::syncToClients);
    }

    public void setTicksSealed(int ticksSealed) {
        this.ticksSealed = ticksSealed;
        setChanged();
    }

    public int getTicksSealed() {
        return ticksSealed;
    }

    private void syncToClients() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag compoundTag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(compoundTag, registries);
        inventory.load(compoundTag.getCompound("inventory"), registries);
        tank.load(compoundTag.getCompound("fluid"));
        ticksSealed = compoundTag.getInt("ticksSealed");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag compoundTag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(compoundTag, registries);
        compoundTag.put("inventory", inventory.save(registries));
        compoundTag.put("fluid", tank.save());
        compoundTag.putInt("ticksSealed", ticksSealed);
    }

    @Override
    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public JarInventory getInventory() {
        return inventory;
    }

    public JarTank getTank() {
        return tank;
    }

    public ItemStack insertItem(ItemStack stack, boolean simulate) {
        ItemStack remainder = stack.copy();
        for (int slot = 0; slot < inventory.getContainerSize() && !remainder.isEmpty(); slot++) {
            if (!inventory.getItem(slot).isEmpty()) {
                continue;
            }

            if (!simulate) {
                inventory.setItem(slot, remainder.copyWithCount(1));
            }
            remainder.shrink(1);
        }
        return remainder;
    }

    public ItemStack extractLastItem() {
        for (int slot = inventory.getContainerSize() - 1; slot >= 0; slot--) {
            ItemStack current = inventory.getItem(slot);
            if (!current.isEmpty()) {
                return inventory.removeItem(slot, current.getCount());
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean hasNoItems() {
        return inventory.isEmpty();
    }

    public static void tick(
            Level level,
            BlockPos blockPos,
            BlockState blockState,
            JarBlockEntity blockEntity
    ) {
        if (level.isClientSide || !blockState.getValue(JarBlock.SEALED)) {
            return;
        }

        List<ItemStack> items = new ArrayList<>();

        for (int slot = 0; slot < blockEntity.inventory.getContainerSize(); slot++) {
            items.add(blockEntity.inventory.getItem(slot));
        }

        JarRecipeInput recipeInput = new JarRecipeInput(
                items,
                blockEntity.tank.getContent()
        );

        Optional<RecipeHolder<JarRecipe>> match = level.getRecipeManager()
                .getRecipeFor(JarredDelightRecipeTypes.JAR.get(), recipeInput, level);

        if (match.isEmpty()) {
            if (blockEntity.ticksSealed != 0) {
                blockEntity.setTicksSealed(0);
            }

            return;
        }

        JarRecipe recipe = match.get().value();

        blockEntity.ticksSealed++;
        blockEntity.setChanged();

        if (blockEntity.ticksSealed < recipe.getRequiredTicks()) {
            return;
        }

        blockEntity.applyRecipeResult(recipe);
        blockEntity.setTicksSealed(0);
    }

    private void applyRecipeResult(JarRecipe recipe) {
        FluidContent outputFluid = recipe.buildOutputFluidStack(tank.getContent());

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            inventory.setItem(slot, ItemStack.EMPTY);
        }

        List<ItemStack> outputs = recipe.getOutputItems();

        for (int slot = 0; slot < inventory.getContainerSize() && slot < outputs.size(); slot++) {
            inventory.setItem(slot, outputs.get(slot).copy());
        }

        tank.setContent(outputFluid);

        setChanged();
    }

    public Optional<JarRecipe> getCurrentRecipe() {
        if (level == null || !getBlockState().getValue(JarBlock.SEALED)) {
            return Optional.empty();
        }

        List<ItemStack> items = new ArrayList<>();

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            items.add(inventory.getItem(slot).copy());
        }

        JarRecipeInput input = new JarRecipeInput(items, tank.getContent());

        return level.getRecipeManager()
                .getRecipeFor(JarredDelightRecipeTypes.JAR.get(), input, level)
                .map(RecipeHolder::value);
    }

    public ItemStack getStackInSlot(int slot) {
        return inventory.getItem(slot);
    }

    public FluidContent getFluid() {
        return tank.getContent();
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            inventory.setItem(i, ItemStack.EMPTY);
        }

        tank.setContent(FluidContent.EMPTY);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NotNull Builder components) {
        super.collectImplicitComponents(components);

        BlockState blockState = getBlockState();
        if (blockState.getValue(JarBlock.SEALED)) {
            CompoundTag tag = new CompoundTag();

            if (getLevel() != null) {
                saveAdditional(tag, getLevel().registryAccess());
                tag.putString(
                        "id",
                        BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(getType()).toString()
                );
            }

            components.set(
                    DataComponents.BLOCK_ENTITY_DATA,
                    CustomData.of(tag)
            );
        }
    }

    @Override
    protected void applyImplicitComponents(@NotNull DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        if (getLevel() != null) {
            loadAdditional(componentInput.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag(), getLevel().registryAccess());
        }
    }
}