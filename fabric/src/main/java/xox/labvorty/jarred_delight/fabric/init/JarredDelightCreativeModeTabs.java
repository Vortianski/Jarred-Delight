package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.init.JarredDelightItems;

public class JarredDelightCreativeModeTabs {
    private static final CreativeModeTab JARRED_DELIGHT = register(
            "jarred_delight",
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.literal("Jarred Delight"))
                    .icon(() -> JarredDelightItems.JAR.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(JarredDelightItems.JAR.get());
                        output.accept(JarredDelightItems.SALT.get());
                        output.accept(JarredDelightItems.SALT_BLOCK.get());
                        output.accept(JarredDelightItems.SALT_BAG.get());
                        output.accept(JarredDelightItems.BRINE_BOTTLE.get());
                        output.accept(JarredDelightItems.CONDENSED_MILK_BOTTLE.get());
                        output.accept(JarredDelightItems.SALO.get());
                        output.accept(JarredDelightItems.PICKLED_TOMATO.get());
                        output.accept(JarredDelightItems.PICKLED_CABBAGE.get());
                        output.accept(JarredDelightItems.PICKLED_COD.get());
                        output.accept(JarredDelightItems.PICKLED_SALMON.get());
                    })
                    .build()
    );

    private static <T extends CreativeModeTab> T register(String name, T creativeModeTab) {
        return Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                creativeModeTab
        );
    }

    public static void register() {}
}
