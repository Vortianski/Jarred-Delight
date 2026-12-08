package xox.labvorty.jarred_delight.neoforge;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.data.jar.FluidContent;
import xox.labvorty.jarred_delight.data.jar.JarTank;

public class NeoForgeJarFluidHandler implements IFluidHandler {
    private final JarTank tank;

    public NeoForgeJarFluidHandler(JarTank tank) {
        this.tank = tank;
    }

    private static FluidStack toStack(FluidContent content) {
        return content.isEmpty() ? FluidStack.EMPTY : new FluidStack(content.fluid(), content.amount());
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public @NotNull FluidStack getFluidInTank(int index) {
        return toStack(tank.getContent());
    }

    @Override
    public int getTankCapacity(int index) {
        return tank.getCapacity();
    }

    @Override
    public boolean isFluidValid(int index, @NotNull FluidStack stack) {
        return tank.isEmpty() || tank.getFluid() == stack.getFluid();
    }

    @Override
    public int fill(FluidStack resource, @NotNull FluidAction action) {
        if (resource.isEmpty()) {
            return 0;
        }
        return tank.fill(resource.getFluid(), resource.getAmount(), action.simulate());
    }

    @Override
    public @NotNull FluidStack drain(FluidStack resource, @NotNull FluidAction action) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        return toStack(tank.drain(resource.getFluid(), resource.getAmount(), action.simulate()));
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, @NotNull FluidAction action) {
        return toStack(tank.drain(maxDrain, action.simulate()));
    }
}