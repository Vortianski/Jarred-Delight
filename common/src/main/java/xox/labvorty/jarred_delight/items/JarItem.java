package xox.labvorty.jarred_delight.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.data.tooltip.JarTooltip;

import java.util.List;
import java.util.Optional;

public class JarItem extends BlockItem {
    public JarItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(
            @NotNull ItemStack stack
    ) {
        CustomData data = stack.get(
                DataComponents.BLOCK_ENTITY_DATA
        );

        if (data == null) {
            return Optional.empty();
        }

        return Optional.of(new JarTooltip(data.copyTag()));
    }
}