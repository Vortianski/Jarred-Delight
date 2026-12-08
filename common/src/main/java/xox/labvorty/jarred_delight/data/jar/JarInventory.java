package xox.labvorty.jarred_delight.data.jar;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class JarInventory extends SimpleContainer {
    private final Runnable onChanged;
    private boolean suppress;

    public JarInventory(int size, @Nullable Runnable onChanged) {
        super(size);
        this.onChanged = onChanged;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (!suppress && onChanged != null) {
            onChanged.run();
        }
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();

        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            CompoundTag entry = new CompoundTag();
            entry.putInt("Slot", slot);
            list.add(stack.save(registries, entry));
        }

        tag.put("Items", list);
        tag.putInt("Size", getContainerSize());
        return tag;
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        suppress = true;
        try {
            clearContent();

            ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                final int slot = entry.getInt("Slot");
                if (slot < 0 || slot >= getContainerSize()) {
                    continue;
                }
                ItemStack.parse(registries, entry).ifPresent(stack -> setItem(slot, stack));
            }
        } finally {
            suppress = false;
        }
    }
}