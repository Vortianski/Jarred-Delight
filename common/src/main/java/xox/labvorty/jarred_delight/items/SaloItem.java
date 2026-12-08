package xox.labvorty.jarred_delight.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class SaloItem extends Item {
    public SaloItem() {
        super(
                new Properties()
                        .food(
                                new FoodProperties.Builder()
                                        .nutrition(6)
                                        .saturationModifier(1f)
                                        .build()
                        )
        );
    }
}
