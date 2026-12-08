package xox.labvorty.jarred_delight;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;

public interface JarredDelightPlatform {
    boolean isModLoaded(String modId);
    @Nullable
    FluidRenderInfo getFluidRenderInfo(Fluid fluid);
    boolean interactWithFluid(Player player, InteractionHand interactionHand, Level level, BlockPos blockPos, Direction direction);
}
