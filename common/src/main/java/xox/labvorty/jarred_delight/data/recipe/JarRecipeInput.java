package xox.labvorty.jarred_delight.data.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.data.jar.FluidContent;

import java.util.List;

public record JarRecipeInput(List<ItemStack> items, FluidContent fluid) implements RecipeInput {
    @Override
    public @NotNull ItemStack getItem(int index) {
        return items.get(index);
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        if (!fluid.isEmpty()) {
            return false;
        }

        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }

        return true;
    }
}