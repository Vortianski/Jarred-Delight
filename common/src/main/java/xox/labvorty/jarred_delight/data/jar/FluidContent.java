package xox.labvorty.jarred_delight.data.jar;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public record FluidContent(Fluid fluid, int amount) {
    public static final FluidContent EMPTY = new FluidContent(Fluids.EMPTY, 0);

    public boolean isEmpty() {
        return fluid == Fluids.EMPTY || amount <= 0;
    }
}