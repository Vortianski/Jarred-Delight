package xox.labvorty.jarred_delight.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.JarredDelightPlatform;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;

public class JarredDelightNeoForgePlatform implements JarredDelightPlatform {
    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public @Nullable FluidRenderInfo getFluidRenderInfo(Fluid fluid) {
        return JarredDelightNeoForgeClientFluids.getFluidRenderInfo(fluid);
    }

    @Override
    public boolean interactWithFluid(Player player, InteractionHand interactionHand, Level level, BlockPos blockPos, Direction direction) {
        return FluidUtil.interactWithFluidHandler(player, interactionHand, level, blockPos, direction);
    }
}