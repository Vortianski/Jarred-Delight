package xox.labvorty.jarred_delight.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.client.renderer.RenderType;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.fabric.init.*;

public final class JarredDelightModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        JarredDelightMod.init(new JarredDelightFabricPlatform());
        JarredDelightFluids.register();
        JarredDelightBlocks.register();
        JarredDelightItems.register();
        JarredDelightBlockEntities.register();
        JarredDelightRecipeTypes.register();
        JarredDelightRecipeSerializers.register();
        JarredDelightCreativeModeTabs.register();
        JarredDelightSoundEvents.register();
        JarredDelightWorldGeneration.register();

        FluidStorage.SIDED.registerForBlockEntity(
                (jarBlockEntity, side) -> jarBlockEntity.getTank().handle(FabricJarFluidStorage::new),
                xox.labvorty.jarred_delight.init.JarredDelightBlockEntities.JAR.get()
        );

        ItemStorage.SIDED.registerForBlockEntity(
                (jarBlockEntity, side) -> InventoryStorage.of(jarBlockEntity.getInventory(), side),
                xox.labvorty.jarred_delight.init.JarredDelightBlockEntities.JAR.get()
        );

        BlockRenderLayerMap.INSTANCE.putBlock(xox.labvorty.jarred_delight.init.JarredDelightBlocks.JAR.get(), RenderType.cutout());
    }
}
