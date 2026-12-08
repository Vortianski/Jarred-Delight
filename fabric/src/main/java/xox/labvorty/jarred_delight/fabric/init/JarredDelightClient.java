package xox.labvorty.jarred_delight.fabric.init;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.jarred_delight.data.tooltip.ClientJarTooltip;
import xox.labvorty.jarred_delight.data.tooltip.JarTooltip;
import xox.labvorty.jarred_delight.init.JarredDelightBlockEntities;
import xox.labvorty.jarred_delight.init.JarredDelightFluids;
import xox.labvorty.jarred_delight.renderers.block_entity.JarBlockEntityRenderer;

public class JarredDelightClient {
    public static void register() {
        registerBER();
        registerFR();
        registerTooltipComponents();
    }

    private static void registerBER() {
        BlockEntityRenderers.register(
                JarredDelightBlockEntities.JAR.get(),
                JarBlockEntityRenderer::new
        );
    }

    private static void registerFR() {
        FluidRenderHandlerRegistry.INSTANCE.register(
                JarredDelightFluids.BRINE.get(),
                SimpleFluidRenderHandler.coloredWater(0xD9C27A)
        );
        FluidRenderHandlerRegistry.INSTANCE.register(
                JarredDelightFluids.MILK.get(),
                new SimpleFluidRenderHandler(
                        ResourceLocation.fromNamespaceAndPath(
                                "jarred_delight", "block/milk_still"
                        ),
                        ResourceLocation.fromNamespaceAndPath(
                                "jarred_delight", "block/milk_flowing"
                        )
                )
        );
        FluidRenderHandlerRegistry.INSTANCE.register(
                JarredDelightFluids.CONDENSED_MILK.get(),
                new SimpleFluidRenderHandler(
                        ResourceLocation.fromNamespaceAndPath(
                                "jarred_delight", "block/condensed_milk_still"
                        ),
                        ResourceLocation.fromNamespaceAndPath(
                                "jarred_delight", "block/condensed_milk_flowing"
                        )
                )
        );

        BlockRenderLayerMap.INSTANCE.putFluids(
                RenderType.translucent(),
                JarredDelightFluids.BRINE.get()
        );
    }

    private static void registerTooltipComponents() {
        TooltipComponentCallback.EVENT.register(component -> {
            if (component instanceof JarTooltip tooltip) {
                return new ClientJarTooltip(tooltip);
            }

            return null;
        });
    }
}
