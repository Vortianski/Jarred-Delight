package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;

public class JarredDelightRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, JarredDelightMod.MOD_ID);
    private static final DeferredHolder<RecipeType<?>, RecipeType<JarRecipe>> JAR = TYPES.register(
            "jar",
            () -> new RecipeType<>() {}
    );

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
        xox.labvorty.jarred_delight.init.JarredDelightRecipeTypes.JAR = JAR;
    }
}
