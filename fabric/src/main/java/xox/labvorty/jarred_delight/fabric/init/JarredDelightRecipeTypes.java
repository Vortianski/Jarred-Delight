package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;

public class JarredDelightRecipeTypes {
    private static final RecipeType<JarRecipe> JAR = register(
            "jar",
            new RecipeType<JarRecipe>() {}
    );

    private static <T extends RecipeType<?>> T register(String name, T recipeType) {
        return Registry.register(
                BuiltInRegistries.RECIPE_TYPE,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                recipeType
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightRecipeTypes.JAR = () -> JAR;
    }
}
