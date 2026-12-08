package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;

public class JarredDelightRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, JarredDelightMod.MOD_ID);
    private static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<JarRecipe>> JAR = SERIALIZERS.register(
            "jar",
            () -> JarRecipe.Serializer.INSTANCE
    );

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
        xox.labvorty.jarred_delight.init.JarredDelightRecipeSerializers.JAR = JAR::get;
    }
}
