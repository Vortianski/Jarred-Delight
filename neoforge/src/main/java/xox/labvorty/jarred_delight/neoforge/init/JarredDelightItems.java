package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.init.JarredDelightBlocks;
import xox.labvorty.jarred_delight.items.*;

public class JarredDelightItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(JarredDelightMod.MOD_ID);
    private static final DeferredHolder<Item, JarItem> JAR = ITEMS.register(
            "jar",
            () -> new JarItem(
                    JarredDelightBlocks.JAR.get(),
                    new Item.Properties()
                            .stacksTo(1)
            )
    );
    private static final DeferredHolder<Item, Item> SALT = ITEMS.register(
            "salt",
            () -> new Item(new Item.Properties())
    );
    private static final DeferredHolder<Item, BlockItem> SALT_BLOCK = ITEMS.register(
            "salt_block",
            () -> new BlockItem(
                    JarredDelightBlocks.SALT_BLOCK.get(),
                    new Item.Properties()
            )
    );
    private static final DeferredHolder<Item, BlockItem> SALT_BAG = ITEMS.register(
            "salt_bag",
            () -> new BlockItem(
                    JarredDelightBlocks.SALT_BAG.get(),
                    new Item.Properties()
            )
    );
    private static final DeferredHolder<Item, BrineBottleItem> BRINE_BOTTLE = ITEMS.register(
            "brine_bottle",
            BrineBottleItem::new
    );
    private static final DeferredHolder<Item, CondensedMilkBottleItem> CONDENSED_MILK_BOTTLE = ITEMS.register(
            "condensed_milk_bottle",
            CondensedMilkBottleItem::new
    );
    private static final DeferredHolder<Item, SaloItem> SALO = ITEMS.register(
            "salo",
            SaloItem::new
    );
    private static final DeferredHolder<Item, PickledTomatoItem> PICKLED_TOMATO = ITEMS.register(
            "pickled_tomato",
            PickledTomatoItem::new
    );
    private static final DeferredHolder<Item, PickledCabbageItem> PICKLED_CABBAGE = ITEMS.register(
            "pickled_cabbage",
            PickledCabbageItem::new
    );
    private static final DeferredHolder<Item, PickledCodItem> PICKLED_COD = ITEMS.register(
            "pickled_cod",
            PickledCodItem::new
    );
    private static final DeferredHolder<Item, PickledSalmonItem> PICKLED_SALMON = ITEMS.register(
            "pickled_salmon",
            PickledSalmonItem::new
    );
    private static final DeferredHolder<Item, PickledMelonSliceItem> PICKLED_MELON_SLICE = ITEMS.register(
            "pickled_melon_slice",
            PickledMelonSliceItem::new
    );
    private static final DeferredHolder<Item, PickledCarrotItem> PICKLED_CARROT = ITEMS.register(
            "pickled_carrot",
            PickledCarrotItem::new
    );
    private static final DeferredHolder<Item, PickledOnionItem> PICKLED_ONION = ITEMS.register(
            "pickled_onion",
            PickledOnionItem::new
    );
    private static final DeferredHolder<Item, PickledBeetrootItem> PICKLED_BEETROOT = ITEMS.register(
            "pickled_beetroot",
            PickledBeetrootItem::new
    );

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        xox.labvorty.jarred_delight.init.JarredDelightItems.JAR = JAR;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALT = SALT;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALT_BLOCK = SALT_BLOCK;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALT_BAG = SALT_BAG;
        xox.labvorty.jarred_delight.init.JarredDelightItems.BRINE_BOTTLE = BRINE_BOTTLE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.CONDENSED_MILK_BOTTLE = CONDENSED_MILK_BOTTLE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.SALO = SALO;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_TOMATO = PICKLED_TOMATO;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_CABBAGE = PICKLED_CABBAGE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_COD = PICKLED_COD;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_SALMON = PICKLED_SALMON;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_MELON_SLICE = PICKLED_MELON_SLICE;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_CARROT = PICKLED_CARROT;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_ONION = PICKLED_ONION;
        xox.labvorty.jarred_delight.init.JarredDelightItems.PICKLED_BEETROOT = PICKLED_BEETROOT;
    }
}
