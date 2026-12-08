package xox.labvorty.jarred_delight.data.tooltip;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record JarTooltip(CompoundTag data) implements TooltipComponent {}