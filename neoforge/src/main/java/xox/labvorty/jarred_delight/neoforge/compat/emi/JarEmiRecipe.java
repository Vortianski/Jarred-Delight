package xox.labvorty.jarred_delight.neoforge.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.data.jar.JarFluidRequirement;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JarEmiRecipe implements EmiRecipe {
    private static final long FLUID_UNITS_PER_MB = isFabric() ? 81L : 1L;

    private static final int SLOT_SIZE = 18;
    private static final int COLUMNS = 3;
    private static final int GRID_WIDTH = COLUMNS * SLOT_SIZE;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 17;
    private static final int GAP = 6;
    private static final int TEXT_HEIGHT = 10;
    private static final int ARROW_X = GRID_WIDTH + GAP;
    private static final int OUTPUT_X = ARROW_X + ARROW_WIDTH + GAP;
    private static final int DISPLAY_WIDTH = OUTPUT_X + GRID_WIDTH;

    private final EmiRecipeCategory category;
    private final ResourceLocation id;
    private final int ticks;

    private final JarFluidRequirement fluidRequirement;
    private final int fluidInputIndex;

    private final List<EmiIngredient> inputs = new ArrayList<>();
    private final List<EmiStack> outputs = new ArrayList<>();

    public JarEmiRecipe(
            EmiRecipeCategory category,
            ResourceLocation recipeId,
            JarRecipe recipe
    ) {
        this.category = category;
        this.id = ResourceLocation.fromNamespaceAndPath(
                recipeId.getNamespace(),
                "/" + recipeId.getPath()
        );
        this.ticks = recipe.getRequiredTicks();
        this.fluidRequirement = recipe.getInputFluid();

        // Item inputs
        for (Ingredient ingredient : recipe.getInputItems()) {
            inputs.add(EmiIngredient.of(ingredient));
        }

        // Fluid input
        if (fluidRequirement.target().isPresent()) {
            fluidInputIndex = inputs.size();
            inputs.add(createFluidIngredient(fluidRequirement));
        } else {
            fluidInputIndex = -1;
        }

        // Item outputs
        for (ItemStack stack : recipe.getOutputItems()) {
            if (!stack.isEmpty()) {
                outputs.add(EmiStack.of(stack));
            }
        }

        // Explicit fluid output
        if (recipe.getOutputFluid().isPresent()
                && recipe.getOutputFluidAmount() > 0) {
            outputs.add(EmiStack.of(
                    recipe.getOutputFluid().get().value(),
                    toEmiAmount(recipe.getOutputFluidAmount())
            ));
        }
    }

    private static EmiIngredient createFluidIngredient(
            JarFluidRequirement requirement
    ) {
        List<EmiStack> options = new ArrayList<>();

        requirement.target().ifPresent(target -> {
            target.ifLeft(fluid ->
                    options.add(createFluidStack(fluid, requirement))
            );

            target.ifRight(tag -> {
                for (Holder<Fluid> holder :
                        BuiltInRegistries.FLUID.getTagOrEmpty(tag)) {

                    Fluid fluid = holder.value();

                    if (fluid.defaultFluidState().isSource()) {
                        options.add(createFluidStack(fluid, requirement));
                    }
                }
            });
        });

        return EmiIngredient.of(options);
    }

    private static EmiStack createFluidStack(
            Fluid fluid,
            JarFluidRequirement requirement
    ) {
        int requiredAmount = requirement.amount();

        EmiStack stack = EmiStack.of(
                fluid,
                toEmiAmount(requiredAmount)
        );

        if (requirement.preservesFluid()) {
            int remainingAmount =
                    requiredAmount - requirement.consumedAmount();

            if (remainingAmount > 0) {
                stack.setRemainder(
                        EmiStack.of(
                                fluid,
                                toEmiAmount(remainingAmount)
                        )
                );
            }
        }

        return stack;
    }

    private static long toEmiAmount(int amount) {
        return amount * FLUID_UNITS_PER_MB;
    }

    private static boolean isFabric() {
        try {
            Class.forName(
                    "net.fabricmc.loader.api.FabricLoader",
                    false,
                    JarEmiRecipe.class.getClassLoader()
            );
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    private static int rowsFor(int count) {
        return Math.max(1, (count + COLUMNS - 1) / COLUMNS);
    }

    private int gridHeight() {
        return Math.max(
                rowsFor(inputs.size()),
                rowsFor(outputs.size())
        ) * SLOT_SIZE;
    }

    private Component timeText() {
        double seconds = ticks / 20.0;

        String formatted = seconds == Math.floor(seconds)
                ? String.valueOf((long) seconds)
                : String.format(Locale.ROOT, "%.1f", seconds);

        return Component.translatable(
                "emi.jarred_delight.jar.time",
                formatted
        );
    }

    private List<Component> getFluidTooltip() {
        List<Component> tooltip = new ArrayList<>();

        int required = fluidRequirement.amount();

        tooltip.add(
                Component.translatable(
                        fluidRequirement.minimum()
                                ? "emi.jarred_delight.jar.fluid.minimum"
                                : "emi.jarred_delight.jar.fluid.exact",
                        required
                ).withStyle(ChatFormatting.GRAY)
        );

        if (fluidRequirement.preservesFluid()) {
            int consumed = fluidRequirement.consumedAmount();

            if (consumed == 0) {
                tooltip.add(
                        Component.translatable(
                                "emi.jarred_delight.jar.fluid.not_consumed"
                        ).withStyle(ChatFormatting.GREEN)
                );
            } else {
                tooltip.add(
                        Component.translatable(
                                "emi.jarred_delight.jar.fluid.consumed",
                                consumed
                        ).withStyle(ChatFormatting.GOLD)
                );
            }

            int remaining = required - consumed;

            if (remaining > 0) {
                tooltip.add(
                        Component.translatable(
                                fluidRequirement.minimum()
                                        ? "emi.jarred_delight.jar.fluid.minimum_remaining"
                                        : "emi.jarred_delight.jar.fluid.remaining",
                                remaining
                        ).withStyle(ChatFormatting.GRAY)
                );
            }
        }

        return tooltip;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return DISPLAY_WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return gridHeight() + TEXT_HEIGHT;
    }

    @Override
    public boolean supportsRecipeTree() {
        // A minimum requirement without explicit consumption
        // replaces the entire tank, making the cost variable.
        return !fluidRequirement.minimum()
                || fluidRequirement.preservesFluid();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int height = gridHeight();

        // Input slots
        int inputOffsetY =
                (height - rowsFor(inputs.size()) * SLOT_SIZE) / 2;

        for (int i = 0; i < inputs.size(); i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;

            int x = column * SLOT_SIZE;
            int y = inputOffsetY + row * SLOT_SIZE;

            if (i == fluidInputIndex) {
                widgets.add(new SlotWidget(inputs.get(i), x, y) {
                    @Override
                    protected void addSlotTooltip(
                            List<ClientTooltipComponent> tooltip
                    ) {
                        super.addSlotTooltip(tooltip);

                        for (Component component : getFluidTooltip()) {
                            tooltip.add(
                                    ClientTooltipComponent.create(
                                            component.getVisualOrderText()
                                    )
                            );
                        }
                    }
                });
            } else {
                widgets.addSlot(inputs.get(i), x, y);
            }
        }

        // Processing arrow
        int arrowY = (height - ARROW_HEIGHT) / 2;

        widgets.addFillingArrow(
                ARROW_X,
                arrowY,
                ticks * 50
        );

        // Processing time
        widgets.addText(
                timeText().getVisualOrderText(),
                ARROW_X + ARROW_WIDTH / 2,
                arrowY + ARROW_HEIGHT + 1,
                0xFFFFFF,
                true
        ).horizontalAlign(TextWidget.Alignment.CENTER);

        // Output slots
        int outputOffsetY =
                (height - rowsFor(outputs.size()) * SLOT_SIZE) / 2;

        for (int i = 0; i < outputs.size(); i++) {
            int column = i % COLUMNS;
            int row = i / COLUMNS;

            widgets.addSlot(
                    outputs.get(i),
                    OUTPUT_X + column * SLOT_SIZE,
                    outputOffsetY + row * SLOT_SIZE
            ).recipeContext(this);
        }
    }
}