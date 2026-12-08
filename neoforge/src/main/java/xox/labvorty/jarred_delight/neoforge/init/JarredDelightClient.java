package xox.labvorty.jarred_delight.neoforge.init;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.data.tooltip.ClientJarTooltip;
import xox.labvorty.jarred_delight.data.tooltip.JarTooltip;
import xox.labvorty.jarred_delight.init.JarredDelightBlockEntities;
import xox.labvorty.jarred_delight.renderers.block_entity.JarBlockEntityRenderer;

@EventBusSubscriber(value = Dist.CLIENT)
public class JarredDelightClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(JarredDelightBlockEntities.JAR.get(), JarBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(
                new IClientFluidTypeExtensions() {
                    @Override
                    public int getTintColor() {
                        return 0xFFD9C27A;
                    }

                    @Override
                    public @NotNull ResourceLocation getStillTexture() {
                        return ResourceLocation.withDefaultNamespace("block/water_still");
                    }

                    @Override
                    public @NotNull ResourceLocation getFlowingTexture() {
                        return ResourceLocation.withDefaultNamespace("block/water_flow");
                    }

                    @Override
                    public @NotNull ResourceLocation getOverlayTexture() {
                        return ResourceLocation.withDefaultNamespace("block/water_overlay");
                    }
                },
                JarredDelightFluids.BRINE_TYPE
        );

        event.registerFluidType(
                new IClientFluidTypeExtensions() {
                    @Override
                    public @NotNull ResourceLocation getStillTexture() {
                        return ResourceLocation.fromNamespaceAndPath("jarred_delight","block/condensed_milk_still");
                    }

                    @Override
                    public @NotNull ResourceLocation getFlowingTexture() {
                        return ResourceLocation.fromNamespaceAndPath("jarred_delight","block/condensed_milk_flowing");
                    }
                },
                JarredDelightFluids.CONDENSED_MILK_TYPE
        );
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(JarTooltip.class, ClientJarTooltip::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    xox.labvorty.jarred_delight.init.JarredDelightFluids.BRINE.get(),
                    RenderType.translucent()
            );
        });
    }
}
