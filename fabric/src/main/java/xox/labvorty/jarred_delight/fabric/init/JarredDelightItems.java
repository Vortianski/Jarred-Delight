package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import vectorwing.farmersdelight.common.registry.ModItems;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.data.jar.JarBottleHandler;
import xox.labvorty.jarred_delight.init.JarredDelightBlocks;
import xox.labvorty.jarred_delight.init.JarredDelightFluids;
import xox.labvorty.jarred_delight.items.*;

public class JarredDelightItems {
    private static final JarItem JAR = register(
            "jar",
            new JarItem(
                    JarredDelightBlocks.JAR.get(),
                    new Item.Properties()
                            .stacksTo(1)
            )
    );
    private static final Item SALT = register(
            "salt",
            new Item(new Item.Properties())
    );
    private static final BlockItem SALT_BLOCK = register(
            "salt_block",
            new BlockItem(
                    JarredDelightBlocks.SALT_BLOCK.get(),
                    new Item.Properties()
            )
    );
    private static final BlockItem SALT_BAG = register(
            "salt_bag",
            new BlockItem(
                    JarredDelightBlocks.SALT_BAG.get(),
                    new Item.Properties()
            )
    );
    private static final BrineBottleItem BRINE_BOTTLE = register(
            "brine_bottle",
            new BrineBottleItem()
    );
    private static final CondensedMilkBottleItem CONDENSED_MILK_BOTTLE = register(
            "condensed_milk_bottle",
            new CondensedMilkBottleItem()
    );
    private static final SaloItem SALO = register(
            "salo",
            new SaloItem()
    );
    private static final PickledTomatoItem PICKLED_TOMATO = register(
            "pickled_tomato",
            new PickledTomatoItem()
    );
    private static final PickledCabbageItem PICKLED_CABBAGE = register(
            "pickled_cabbage",
            new PickledCabbageItem()
    );
    private static final PickledSalmonItem PICKLED_SALMON = register(
            "pickled_salmon",
            new PickledSalmonItem()
    );
    private static final PickledCodItem PICKLED_COD = register(
            "pickled_cod",
            new PickledCodItem()
    );
    private static final PickledMelonSliceItem PICKLED_MELON_SLICE = register(
            "pickled_melon_slice",
            new PickledMelonSliceItem()
    );
    private static final PickledCarrotItem PICKLED_CARROT = register(
            "pickled_carrot",
            new PickledCarrotItem()
    );
    private static final PickledOnionItem PICKLED_ONION = register(
            "pickled_onion",
            new PickledOnionItem()
    );
    private static final PickledBeetrootItem PICKLED_BEETROOT = register(
            "pickled_beetroot",
            new PickledBeetrootItem()
    );

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                item
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightItems.JAR = () -> JAR;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALT = () -> SALT;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALT_BLOCK = () -> SALT_BLOCK;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALT_BAG = () -> SALT_BAG;
        xox.labvorty.jarred_delight.init.JarredDelightItems.BRINE_BOTTLE = () -> BRINE_BOTTLE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.CONDENSED_MILK_BOTTLE = () -> CONDENSED_MILK_BOTTLE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALO = () -> SALO;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_TOMATO = () -> PICKLED_TOMATO;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_CABBAGE = () -> PICKLED_CABBAGE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_SALMON = () -> PICKLED_SALMON;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_COD = () -> PICKLED_COD;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_MELON_SLICE = () -> PICKLED_MELON_SLICE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_CARROT = () -> PICKLED_CARROT;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_ONION = () -> PICKLED_ONION;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_BEETROOT = () -> PICKLED_BEETROOT;

        JarBottleHandler.register(
                () -> JarredDelightFluids.BRINE.get(),
                () -> xox.labvorty.jarred_delight.init.JarredDelightItems.BRINE_BOTTLE.get()
        );

        JarBottleHandler.register(
                () -> JarredDelightFluids.MILK.get(),
                ModItems.MILK_BOTTLE
        );

        JarBottleHandler.register(
                () -> JarredDelightFluids.CONDENSED_MILK.get(),
                () -> xox.labvorty.jarred_delight.init.JarredDelightItems.CONDENSED_MILK_BOTTLE.get()
        );
    }
}
