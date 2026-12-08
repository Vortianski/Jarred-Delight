package xox.labvorty.jarred_delight.neoforge.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;

public enum JarProgressProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof JarBlockEntity jar)) {
            return;
        }

        jar.getCurrentRecipe().ifPresent(recipe -> {
            data.putInt("Progress", jar.getTicksSealed());
            data.putInt("Required", recipe.getRequiredTicks());
        });
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();

        if (!data.contains("Progress") || !data.contains("Required")) {
            return;
        }

        int progress = data.getInt("Progress");
        int required = data.getInt("Required");

        if (required <= 0) {
            return;
        }

        int percentage = Math.clamp((int)(progress * 100.0F / required), 0, 100);

        tooltip.add(Component.translatable(
                "tooltip.jarred_delight.jar_progress",
                percentage
        ));
    }

    @Override
    public ResourceLocation getUid() {
        return JarredDelightJadePlugin.JAR_PROGRESS;
    }

    @Override
    public int getDefaultPriority() {
        return 1000;
    }
}