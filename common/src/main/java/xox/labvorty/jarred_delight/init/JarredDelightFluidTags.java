package xox.labvorty.jarred_delight.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class JarredDelightFluidTags {
    public static final TagKey<Fluid> BRINE = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("jarred_delight", "brine")
    );
}
