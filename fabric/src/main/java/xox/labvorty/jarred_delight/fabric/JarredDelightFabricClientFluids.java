package xox.labvorty.jarred_delight.fabric;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;

final class JarredDelightFabricClientFluids {
    private JarredDelightFabricClientFluids() {
    }

    static @Nullable FluidRenderInfo getFluidRenderInfo(Fluid fluid) {
        FluidVariant variant = FluidVariant.of(fluid);
        TextureAtlasSprite sprite = FluidVariantRendering.getSprite(variant);
        if (sprite == null) {
            return null;
        }

        return new FluidRenderInfo(sprite, 0xFF000000 | FluidVariantRendering.getColor(variant));
    }
}