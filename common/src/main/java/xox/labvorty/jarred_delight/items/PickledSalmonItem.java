package xox.labvorty.jarred_delight.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class PickledSalmonItem extends Item {
    public PickledSalmonItem() {
        super(
                new Properties()
                        .food(
                                new FoodProperties.Builder()
                                        .nutrition(5)
                                        .saturationModifier(0.8f)
                                        .build()
                        )
        );
    }
}
