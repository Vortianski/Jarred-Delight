package xox.labvorty.jarred_delight.fabric.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.EmiWorldInteractionRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import xox.labvorty.jarred_delight.data.jar.JarBottle;
import xox.labvorty.jarred_delight.data.jar.JarBottleHandler;
import xox.labvorty.jarred_delight.data.jar.JarTank;
import xox.labvorty.jarred_delight.data.recipe.JarRecipe;
import xox.labvorty.jarred_delight.init.JarredDelightBlocks;
import xox.labvorty.jarred_delight.init.JarredDelightItems;
import xox.labvorty.jarred_delight.init.JarredDelightRecipeTypes;

@EmiEntrypoint
public class JarredDelightEmiPlugin implements EmiPlugin {
    public static final ResourceLocation CATEGORY_ID = ResourceLocation.fromNamespaceAndPath("jarred_delight", "jar");

    @Override
    public void register(EmiRegistry registry) {
        EmiStack jar = EmiStack.of(JarredDelightItems.JAR.get());
        EmiRecipeCategory category = new EmiRecipeCategory(CATEGORY_ID, jar);

        registry.addCategory(category);
        registry.addWorkstation(category, jar);

        for (RecipeHolder<JarRecipe> holder : registry.getRecipeManager().getAllRecipesFor(JarredDelightRecipeTypes.JAR.get())) {
            registry.addRecipe(new JarEmiRecipe(category, holder.id(), holder.value()));
        }

        registerBottleInteractions(registry);
    }

    private void registerBottleInteractions(EmiRegistry registry) {
        for (JarBottle bottle : JarBottleHandler.getBottles()) {
            Fluid fluid = bottle.fluid().get();
            ItemStack output = bottle.filledBottle().get();

            if (output.isEmpty()) {
                continue;
            }

            ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(fluid);
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(output.getItem());

            ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                    "jarred_delight",
                    "/world/bottling/"
                            + fluidId.getNamespace() + "/"
                            + fluidId.getPath() + "/"
                            + itemId.getNamespace() + "/"
                            + itemId.getPath()
            );

            ItemStack filledJar = createFluidJar(fluid, bottle.amount());
            ItemStack emptyJar = new ItemStack(JarredDelightBlocks.JAR.get());

            // Extracting fluid from a jar
            registry.addRecipe(
                    EmiWorldInteractionRecipe.builder()
                            .id(recipeId)
                            .leftInput(EmiStack.of(filledJar))
                            .rightInput(EmiStack.of(Items.GLASS_BOTTLE), false)
                            .output(EmiStack.of(emptyJar))
                            .output(EmiStack.of(output))
                            .supportsRecipeTree(false)
                            .build()
            );

            registry.addRecipe(
                    EmiWorldInteractionRecipe.builder()
                            .id(recipeId.withSuffix("/emptying"))
                            .leftInput(EmiStack.of(emptyJar))
                            .rightInput(EmiStack.of(output), false)
                            .output(EmiStack.of(filledJar))
                            .output(EmiStack.of(Items.GLASS_BOTTLE))
                            .supportsRecipeTree(false)
                            .build()
            );
        }
    }

    private ItemStack createFluidJar(Fluid fluid, int amount) {
        ItemStack stack = new ItemStack(JarredDelightBlocks.JAR.get());

        JarTank tank = new JarTank(JarTank.CAPACITY, () -> {});
        tank.fill(fluid, amount, false);

        CompoundTag tag = new CompoundTag();

        tag.put("fluid", tank.save());
        tag.put("inventory", new CompoundTag());
        tag.putInt("ticksSealed", 0);
        tag.putString("id", "jarred_delight:jar");

        stack.set(
                DataComponents.BLOCK_ENTITY_DATA,
                CustomData.of(tag)
        );

        return stack;
    }
}
