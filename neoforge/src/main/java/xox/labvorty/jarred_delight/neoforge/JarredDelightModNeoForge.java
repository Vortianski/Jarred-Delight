package xox.labvorty.jarred_delight.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForgeMod;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.neoforge.init.*;

@Mod(JarredDelightMod.MOD_ID)
public final class JarredDelightModNeoForge {
    public JarredDelightModNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeMod.enableMilkFluid();
        JarredDelightMod.init(new JarredDelightNeoForgePlatform());
        JarredDelightBlocks.register(modEventBus);
        JarredDelightBlockEntities.register(modEventBus);
        JarredDelightItems.register(modEventBus);
        JarredDelightRecipeTypes.register(modEventBus);
        JarredDelightRecipeSerializers.register(modEventBus);
        JarredDelightCreativeModeTabs.register(modEventBus);
        JarredDelightFluids.register(modEventBus);
        JarredDelightSoundEvents.register(modEventBus);
    }
}
