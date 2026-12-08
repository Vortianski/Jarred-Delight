package xox.labvorty.jarred_delight.data.jar;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import java.util.function.Predicate;
import java.util.function.Supplier;

public record JarBottle(
        Supplier<? extends Fluid> fluid,
        Predicate<ItemStack> isFilledBottle,
        Supplier<ItemStack> filledBottle,
        int amount
) {}