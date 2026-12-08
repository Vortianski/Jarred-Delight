
package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.fabric.fluids.BrineFluid;
import xox.labvorty.jarred_delight.fabric.fluids.CondensedMilkFluid;
import xox.labvorty.jarred_delight.fabric.fluids.MilkFluid;

public class JarredDelightFluids {
    private static final BrineFluid BRINE = register(
            "brine",
            new BrineFluid()
    );
    private static final MilkFluid MILK = register(
            "milk",
            new MilkFluid()
    );
    private static final CondensedMilkFluid CONDENSED_MILK = register(
            "condensed_milk",
            new CondensedMilkFluid()
    );

    private static <T extends Fluid> T register(String name, T fluid) {
        return Registry.register(
                BuiltInRegistries.FLUID,
                ResourceLocation.fromNamespaceAndPath(
                        JarredDelightMod.MOD_ID, name
                ),
                fluid
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightFluids.BRINE = () -> BRINE;
        xox.labvorty.jarred_delight.init.JarredDelightFluids.MILK = () -> MILK;
        xox.labvorty.jarred_delight.init.JarredDelightFluids.CONDENSED_MILK = () -> CONDENSED_MILK;
    }
}
