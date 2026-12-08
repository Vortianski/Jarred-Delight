package xox.labvorty.jarred_delight.neoforge.init;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import vectorwing.farmersdelight.common.registry.ModItems;
import xox.labvorty.jarred_delight.data.jar.JarBottleHandler;
import xox.labvorty.jarred_delight.init.JarredDelightBlockEntities;
import xox.labvorty.jarred_delight.init.JarredDelightFluids;
import xox.labvorty.jarred_delight.init.JarredDelightItems;
import xox.labvorty.jarred_delight.neoforge.NeoForgeJarFluidHandler;

@EventBusSubscriber
public class JarredDelightInitialization {
    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                JarredDelightBlockEntities.JAR.get(),
                (jarBlockEntity, side) -> jarBlockEntity.getTank().handle(NeoForgeJarFluidHandler::new)
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                JarredDelightBlockEntities.JAR.get(),
                (jarBlockEntity, side) -> new InvWrapper(jarBlockEntity.getInventory())
        );
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            JarBottleHandler.register(
                    () -> JarredDelightFluids.BRINE.get(),
                    () -> JarredDelightItems.BRINE_BOTTLE.get()
            );

            JarBottleHandler.register(
                    () -> JarredDelightFluids.MILK.get(),
                    ModItems.MILK_BOTTLE
            );

            JarBottleHandler.register(
                    () -> JarredDelightFluids.CONDENSED_MILK.get(),
                    () -> JarredDelightItems.CONDENSED_MILK_BOTTLE.get()
            );
        });
    }
}
