package xox.labvorty.jarred_delight.neoforge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;

final class JarredDelightNeoForgeClientFluids {
    static @Nullable FluidRenderInfo getFluidRenderInfo(Fluid fluid) {
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid);
        ResourceLocation texture = extensions.getStillTexture();
        if (texture == null) {
            return null;
        }

        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(texture);

        return new FluidRenderInfo(sprite, extensions.getTintColor());
    }
}