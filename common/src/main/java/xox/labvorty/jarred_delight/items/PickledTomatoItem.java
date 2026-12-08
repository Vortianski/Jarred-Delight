package xox.labvorty.jarred_delight.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class PickledTomatoItem extends Item {
    public PickledTomatoItem() {
        super(
                new Properties()
                        .food(
                                new FoodProperties.Builder()
                                        .nutrition(3)
                                        .saturationModifier(0.8f)
                                        .build()
                        )
        );
    }
}
