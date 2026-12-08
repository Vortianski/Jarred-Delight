package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import xox.labvorty.jarred_delight.JarredDelightMod;

public class JarredDelightFluids {
    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, JarredDelightMod.MOD_ID);
    public static final DeferredHolder<FluidType, FluidType> BRINE_TYPE = FLUID_TYPES.register(
            "brine",
            id -> new FluidType(
                    FluidType.Properties.create()
                            .descriptionId("fluid.jarred_delight.brine")
                            .canSwim(false)
                            .canDrown(false)
                            .canExtinguish(false)
                            .density(1030)
                            .viscosity(1100)
            )
    );
    public static final DeferredHolder<FluidType, FluidType> CONDENSED_MILK_TYPE = FLUID_TYPES.register(
            "condensed_milk",
            id -> new FluidType(
                    FluidType.Properties.create()
                            .descriptionId("fluid.jarred_delight.condensed_milk")
                            .canSwim(false)
                            .canDrown(false)
                            .canExtinguish(false)
                            .density(1030)
                            .viscosity(1100)
            )
    );

    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, JarredDelightMod.MOD_ID);
    private static final DeferredHolder<Fluid, Fluid> BRINE = FLUIDS.register(
            "brine",
            () -> new BaseFlowingFluid.Source(
                    new BaseFlowingFluid.Properties(
                            BRINE_TYPE,
                            JarredDelightFluids.BRINE,
                            JarredDelightFluids.BRINE
                    )
            )
    );
    private static final DeferredHolder<Fluid, Fluid> CONDENSED_MILK = FLUIDS.register(
            "condensed_milk",
            () -> new BaseFlowingFluid.Source(
                    new BaseFlowingFluid.Properties(
                            CONDENSED_MILK_TYPE,
                            JarredDelightFluids.CONDENSED_MILK,
                            JarredDelightFluids.CONDENSED_MILK
                    )
            )
    );

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
        xox.labvorty.jarred_delight.init.JarredDelightFluids.BRINE = BRINE;
        xox.labvorty.jarred_delight.init.JarredDelightFluids.MILK = NeoForgeMod.MILK;
        xox.labvorty.jarred_delight.init.JarredDelightFluids.CONDENSED_MILK = CONDENSED_MILK;
    }
}