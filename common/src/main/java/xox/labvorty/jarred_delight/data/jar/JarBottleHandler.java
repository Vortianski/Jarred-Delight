package xox.labvorty.jarred_delight.data.jar;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class JarBottleHandler {
    public static final int DEFAULT_AMOUNT = 250;
    private static final List<JarBottle> BOTTLES = new ArrayList<>();

    public static void register(JarBottle bottle) {
        BOTTLES.add(bottle);
    }

    public static void register(Supplier<? extends Fluid> fluid, Supplier<? extends Item> bottleItem) {
        register(fluid, bottleItem, DEFAULT_AMOUNT);
    }

    public static void register(Supplier<? extends Fluid> fluid, Supplier<? extends Item> bottleItem, int amount) {
        register(new JarBottle(
                fluid,
                stack -> stack.is(bottleItem.get()),
                () -> new ItemStack(bottleItem.get()),
                amount
        ));
    }

    public static boolean tryHandle(ItemStack stack, Level level, BlockPos pos, Player player, JarBlockEntity jar) {
        if (stack.isEmpty()) {
            return false;
        }

        JarTank tank = jar.getTank();

        if (stack.is(Items.GLASS_BOTTLE)) {
            for (JarBottle bottle : BOTTLES) {
                if (tank.isEmpty() || tank.getFluid() != bottle.fluid().get() || tank.getAmount() < bottle.amount()) {
                    continue;
                }

                if (!level.isClientSide) {
                    tank.drain(bottle.amount(), false);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    tryInsertOrDrop(player, bottle.filledBottle().get());
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                }

                return true;
            }

            return false;
        }

        for (JarBottle bottle : BOTTLES) {
            if (!bottle.isFilledBottle().test(stack)) {
                continue;
            }

            Fluid fluid = bottle.fluid().get();
            if (tank.fill(fluid, bottle.amount(), true) < bottle.amount()) {
                return false;
            }

            if (!level.isClientSide) {
                tank.fill(fluid, bottle.amount(), false);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    tryInsertOrDrop(player, new ItemStack(Items.GLASS_BOTTLE));
                }
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return true;
        }

        return false;
    }

    private static void tryInsertOrDrop(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;

        ItemStack stackCopy = stack.copy();
        int totalCountBefore = player.getInventory().items.stream()
                .filter(s -> !s.isEmpty())
                .mapToInt(ItemStack::getCount)
                .sum();

        if (!player.getInventory().add(stackCopy)) {
            player.drop(stack, false);
        } else {
            int totalCountAfter = player.getInventory().items.stream()
                    .filter(s -> !s.isEmpty())
                    .mapToInt(ItemStack::getCount)
                    .sum();

            if (totalCountBefore == totalCountAfter) {
                player.drop(stack, false);
            }
        }
    }

    public static List<JarBottle> getBottles() {
        return List.copyOf(BOTTLES);
    }
}