package xox.labvorty.jarred_delight.data.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.data.jar.FluidContent;
import xox.labvorty.jarred_delight.data.jar.JarFluidRequirement;
import xox.labvorty.jarred_delight.data.jar.JarTank;
import xox.labvorty.jarred_delight.init.JarredDelightRecipeSerializers;
import xox.labvorty.jarred_delight.init.JarredDelightRecipeTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JarRecipe implements Recipe<JarRecipeInput> {
    public static final int MAX_ITEMS = 5;
    public static final int TANK_CAPACITY = JarTank.CAPACITY;

    private final JarFluidRequirement inputFluid;
    private final List<Ingredient> inputItems;
    private final int requiredTicks;
    private final Optional<Holder<Fluid>> outputFluid;
    private final int outputFluidAmount;
    private final List<ItemStack> outputItems;

    public JarRecipe(
            JarFluidRequirement inputFluid,
            List<Ingredient> inputItems,
            int requiredTicks,
            Optional<Holder<Fluid>> outputFluid,
            int outputFluidAmount,
            List<ItemStack> outputItems
    ) {
        this.inputFluid = inputFluid;
        this.inputItems = List.copyOf(inputItems);
        this.requiredTicks = requiredTicks;
        this.outputFluid = outputFluid;
        this.outputFluidAmount = outputFluidAmount;
        this.outputItems = List.copyOf(outputItems);
    }

    public JarFluidRequirement getInputFluid() {
        return inputFluid;
    }

    public List<Ingredient> getInputItems() {
        return inputItems;
    }

    public int getRequiredTicks() {
        return requiredTicks;
    }

    public Optional<Holder<Fluid>> getOutputFluid() {
        return outputFluid;
    }

    public int getOutputFluidAmount() {
        return outputFluidAmount;
    }

    public List<ItemStack> getOutputItems() {
        return outputItems;
    }

    public boolean preservesInputFluid() {
        return inputFluid.preservesFluid();
    }

    public FluidContent buildOutputFluidStack() {
        return outputFluid
                .filter(holder -> outputFluidAmount > 0)
                .map(holder -> new FluidContent(
                        holder.value(),
                        outputFluidAmount
                ))
                .orElse(FluidContent.EMPTY);
    }

    public FluidContent buildOutputFluidStack(FluidContent input) {
        if (inputFluid.preservesFluid()) {
            if (input.isEmpty()) {
                return FluidContent.EMPTY;
            }

            int remaining =
                    input.amount() - inputFluid.consumedAmount();

            if (remaining <= 0) {
                return FluidContent.EMPTY;
            }

            return new FluidContent(
                    input.fluid(),
                    remaining
            );
        }

        return buildOutputFluidStack();
    }

    @Override
    public boolean matches(
            JarRecipeInput input,
            @NotNull Level level
    ) {
        if (!inputFluid.matches(input.fluid(), TANK_CAPACITY)) {
            return false;
        }

        List<ItemStack> available = new ArrayList<>();

        for (ItemStack stack : input.items()) {
            if (!stack.isEmpty()) {
                available.add(stack);
            }
        }

        if (available.size() != inputItems.size()) {
            return false;
        }

        return assign(
                available,
                0,
                new boolean[inputItems.size()]
        );
    }

    private boolean assign(
            List<ItemStack> stacks,
            int index,
            boolean[] used
    ) {
        if (index == stacks.size()) {
            return true;
        }

        ItemStack stack = stacks.get(index);

        for (int i = 0; i < inputItems.size(); i++) {
            if (used[i] || !inputItems.get(i).test(stack)) {
                continue;
            }

            used[i] = true;

            if (assign(stacks, index + 1, used)) {
                return true;
            }

            used[i] = false;
        }

        return false;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(inputItems);
        return list;
    }

    @Override
    public @NotNull ItemStack assemble(
            @NotNull JarRecipeInput input,
            HolderLookup.@NotNull Provider registries
    ) {
        return outputItems.isEmpty()
                ? ItemStack.EMPTY
                : outputItems.getFirst().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(
            HolderLookup.@NotNull Provider registries
    ) {
        return outputItems.isEmpty()
                ? ItemStack.EMPTY
                : outputItems.getFirst().copy();
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return JarredDelightRecipeSerializers.JAR.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return JarredDelightRecipeTypes.JAR.get();
    }

    public static class Serializer
            implements RecipeSerializer<JarRecipe> {

        public static Serializer INSTANCE = new Serializer();

        private static final MapCodec<JarRecipe> CODEC =
                RecordCodecBuilder.<JarRecipe>mapCodec(instance ->
                        instance.group(
                                JarFluidRequirement.CODEC
                                        .fieldOf("input_fluid")
                                        .forGetter(JarRecipe::getInputFluid),

                                Ingredient.CODEC_NONEMPTY
                                        .listOf()
                                        .validate(list ->
                                                list.size() > MAX_ITEMS
                                                        ? DataResult.error(() ->
                                                                "input_items must contain at most "
                                                                        + MAX_ITEMS
                                                                        + " entries")
                                                        : DataResult.success(list)
                                        )
                                        .optionalFieldOf(
                                                "input_items",
                                                List.of()
                                        )
                                        .forGetter(JarRecipe::getInputItems),

                                Codec.intRange(1, Integer.MAX_VALUE)
                                        .fieldOf("ticks")
                                        .forGetter(JarRecipe::getRequiredTicks),

                                BuiltInRegistries.FLUID.holderByNameCodec()
                                        .optionalFieldOf("output_fluid")
                                        .forGetter(JarRecipe::getOutputFluid),

                                Codec.intRange(0, TANK_CAPACITY)
                                        .optionalFieldOf(
                                                "output_fluid_amount",
                                                0
                                        )
                                        .forGetter(JarRecipe::getOutputFluidAmount),

                                ItemStack.STRICT_CODEC
                                        .listOf()
                                        .validate(list ->
                                                list.size() > MAX_ITEMS
                                                        ? DataResult.error(() ->
                                                                "output_items must contain at most "
                                                                        + MAX_ITEMS
                                                                        + " entries")
                                                        : DataResult.success(list)
                                        )
                                        .optionalFieldOf(
                                                "output_items",
                                                List.of()
                                        )
                                        .forGetter(JarRecipe::getOutputItems)
                        ).apply(instance, JarRecipe::new)
                ).validate(Serializer::validate);

        public static final StreamCodec<
                RegistryFriendlyByteBuf, JarRecipe
                > STREAM_CODEC = StreamCodec.of(
                        Serializer::toNetwork,
                        Serializer::fromNetwork
                );

        private static DataResult<JarRecipe> validate(JarRecipe recipe) {
            boolean hasFluid =
                    recipe.outputFluid.isPresent()
                            && recipe.outputFluid.get().value() != Fluids.EMPTY;

            if (hasFluid && recipe.outputFluidAmount <= 0) {
                return DataResult.error(
                        () -> "output_fluid requires output_fluid_amount greater than 0"
                );
            }

            if (!hasFluid && (
                    recipe.outputFluidAmount > 0
                            || recipe.outputFluid.isPresent()
            )) {
                return DataResult.error(
                        () -> "output_fluid_amount requires a non-empty output_fluid"
                );
            }

            if (recipe.preservesInputFluid()
                    && recipe.outputFluid.isPresent()) {
                return DataResult.error(
                        () -> "Cannot specify both consume and output_fluid"
                );
            }

            if (!hasFluid && recipe.outputItems.isEmpty()) {
                return DataResult.error(
                        () -> "Recipe must produce at least one item or a fluid"
                );
            }

            return DataResult.success(recipe);
        }

        @Override
        public @NotNull MapCodec<JarRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<
                RegistryFriendlyByteBuf, JarRecipe
                > streamCodec() {
            return STREAM_CODEC;
        }

        private static JarRecipe fromNetwork(
                RegistryFriendlyByteBuf buffer
        ) {
            JarFluidRequirement inputFluid =
                    JarFluidRequirement.STREAM_CODEC.decode(buffer);

            List<Ingredient> inputItems =
                    ByteBufCodecs.collection(
                            ArrayList::new,
                            Ingredient.CONTENTS_STREAM_CODEC
                    ).decode(buffer);

            int ticks = ByteBufCodecs.VAR_INT.decode(buffer);

            Optional<Holder<Fluid>> outputFluid =
                    ByteBufCodecs.optional(
                            ByteBufCodecs.holderRegistry(Registries.FLUID)
                    ).decode(buffer);

            int outputFluidAmount =
                    ByteBufCodecs.VAR_INT.decode(buffer);

            List<ItemStack> outputItems =
                    ItemStack.LIST_STREAM_CODEC.decode(buffer);

            return new JarRecipe(
                    inputFluid,
                    inputItems,
                    ticks,
                    outputFluid,
                    outputFluidAmount,
                    outputItems
            );
        }

        private static void toNetwork(
                RegistryFriendlyByteBuf buffer,
                JarRecipe recipe
        ) {
            JarFluidRequirement.STREAM_CODEC.encode(
                    buffer,
                    recipe.inputFluid
            );

            ByteBufCodecs.collection(
                    ArrayList::new,
                    Ingredient.CONTENTS_STREAM_CODEC
            ).encode(
                    buffer,
                    new ArrayList<>(recipe.inputItems)
            );

            ByteBufCodecs.VAR_INT.encode(
                    buffer,
                    recipe.requiredTicks
            );

            ByteBufCodecs.optional(
                    ByteBufCodecs.holderRegistry(Registries.FLUID)
            ).encode(
                    buffer,
                    recipe.outputFluid
            );

            ByteBufCodecs.VAR_INT.encode(
                    buffer,
                    recipe.outputFluidAmount
            );

            ItemStack.LIST_STREAM_CODEC.encode(
                    buffer,
                    recipe.outputItems
            );
        }
    }
}