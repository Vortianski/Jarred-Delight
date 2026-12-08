package xox.labvorty.jarred_delight.data.jar;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class JarTank {
    public static final int CAPACITY = 1000;

    private final int capacity;
    private final Runnable onChanged;
    private Fluid fluid = Fluids.EMPTY;
    private int amount;
    private Object handle;

    public JarTank(int capacity, @Nullable Runnable onChanged) {
        this.capacity = capacity;
        this.onChanged = onChanged;
    }

    public Fluid getFluid() {
        return fluid;
    }

    public int getAmount() {
        return amount;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isEmpty() {
        return fluid == Fluids.EMPTY || amount <= 0;
    }

    public FluidContent getContent() {
        return isEmpty() ? FluidContent.EMPTY : new FluidContent(fluid, amount);
    }

    public void setContent(FluidContent content) {
        if (content.isEmpty()) {
            fluid = Fluids.EMPTY;
            amount = 0;
        } else {
            fluid = content.fluid();
            amount = Math.min(content.amount(), capacity);
        }
        changed();
    }

    public int fill(Fluid toFill, int maxAmount, boolean simulate) {
        if (toFill == Fluids.EMPTY || maxAmount <= 0) {
            return 0;
        }

        int current = isEmpty() ? 0 : amount;
        if (current > 0 && fluid != toFill) {
            return 0;
        }

        int accepted = Math.min(maxAmount, capacity - current);
        if (accepted <= 0) {
            return 0;
        }

        if (!simulate) {
            fluid = toFill;
            amount = current + accepted;
            changed();
        }

        return accepted;
    }

    public FluidContent drain(int maxAmount, boolean simulate) {
        if (isEmpty() || maxAmount <= 0) {
            return FluidContent.EMPTY;
        }

        int drained = Math.min(maxAmount, amount);
        FluidContent result = new FluidContent(fluid, drained);

        if (!simulate) {
            amount -= drained;
            if (amount <= 0) {
                fluid = Fluids.EMPTY;
                amount = 0;
            }
            changed();
        }

        return result;
    }

    public FluidContent drain(Fluid toDrain, int maxAmount, boolean simulate) {
        if (isEmpty() || fluid != toDrain) {
            return FluidContent.EMPTY;
        }
        return drain(maxAmount, simulate);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (!isEmpty()) {
            tag.putString("id", BuiltInRegistries.FLUID.getKey(fluid).toString());
            tag.putInt("amount", amount);
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        fluid = Fluids.EMPTY;
        amount = 0;

        if (!tag.contains("id")) {
            return;
        }

        ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
        if (id == null) {
            return;
        }

        Fluid loaded = BuiltInRegistries.FLUID.get(id);
        int loadedAmount = tag.getInt("amount");
        if (loaded != Fluids.EMPTY && loadedAmount > 0) {
            fluid = loaded;
            amount = Math.min(loadedAmount, capacity);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T handle(Function<JarTank, T> factory) {
        if (handle == null) {
            handle = factory.apply(this);
        }

        return (T) handle;
    }

    private void changed() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}