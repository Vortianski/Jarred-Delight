package xox.labvorty.jarred_delight.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class PickledCodItem extends Item {
    public PickledCodItem() {
        super(
                new Properties()
                        .food(
                                new FoodProperties.Builder()
                                        .nutrition(4)
                                        .saturationModifier(0.9f)
                                        .build()
                        )
        );
    }
}
