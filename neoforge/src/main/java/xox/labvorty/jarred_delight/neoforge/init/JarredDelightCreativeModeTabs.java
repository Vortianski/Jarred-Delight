package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.init.JarredDelightItems;

public class JarredDelightCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, JarredDelightMod.MOD_ID);
    private static final DeferredHolder<CreativeModeTab, CreativeModeTab> JARRED_DELIGHT = CREATIVE_MODE_TABS.register(
            "jarred_delight",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Jarred Delight"))
                    .icon(() -> JarredDelightItems.JAR.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(JarredDelightItems.JAR.get());
                        output.accept(JarredDelightItems.SALT.get());
                        output.accept(JarredDelightItems.SALT_BLOCK.get());
                        output.accept(JarredDelightItems.SALT_BAG.get());
                        output.accept(JarredDelightItems.BRINE_BOTTLE.get());
                        output.accept(JarredDelightItems.CONDENSED_MILK_BOTTLE.get());
                        output.accept(JarredDelightItems.CONDENSED_MILK_BOTTLE.get());
                        output.accept(JarredDelightItems.SALO.get());
                        output.accept(JarredDelightItems.PICKLED_TOMATO.get());
                        output.accept(JarredDelightItems.PICKLED_CABBAGE.get());
                        output.accept(JarredDelightItems.PICKLED_COD.get());
                        output.accept(JarredDelightItems.PICKLED_SALMON.get());
                        output.accept(JarredDelightItems.PICKLED_MELON_SLICE.get());
                    })
                    .build()
    );

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
