package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;

public class JarredDelightRecipeSerializers {
    private static final RecipeSerializer<JarRecipe> JAR = register(
            "jar",
            JarRecipe.Serializer.INSTANCE
    );

    private static <T extends RecipeSerializer<?>> T register(String name, T recipeSerializer) {
        return Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                recipeSerializer
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightRecipeSerializers.JAR = () -> JAR;
    }
}
