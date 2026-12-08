package xox.labvorty.jarred_delight.neoforge.compat.jade;

import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import xox.labvorty.jarred_delight.blocks.JarBlock;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;

@WailaPlugin
public class JarredDelightJadePlugin implements IWailaPlugin {
    public static final ResourceLocation JAR_PROGRESS = ResourceLocation.fromNamespaceAndPath("jarred_delight", "jar_progress");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(
                JarProgressProvider.INSTANCE,
                JarBlockEntity.class
        );
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(
                JarProgressProvider.INSTANCE,
                JarBlock.class
        );
    }
}