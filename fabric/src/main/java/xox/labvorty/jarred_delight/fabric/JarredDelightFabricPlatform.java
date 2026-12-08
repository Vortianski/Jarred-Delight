package xox.labvorty.jarred_delight.fabric;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.jarred_delight.JarredDelightPlatform;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;

public class JarredDelightFabricPlatform implements JarredDelightPlatform {
    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public @Nullable FluidRenderInfo getFluidRenderInfo(Fluid fluid) {
        return JarredDelightFabricClientFluids.getFluidRenderInfo(fluid);
    }

    @Override
    public boolean interactWithFluid(Player player, InteractionHand interactionHand, Level level, BlockPos blockPos, Direction direction) {
        Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, blockPos, direction);
        return storage != null && FluidStorageUtil.interactWithFluidStorage(storage, player, interactionHand);
    }
}