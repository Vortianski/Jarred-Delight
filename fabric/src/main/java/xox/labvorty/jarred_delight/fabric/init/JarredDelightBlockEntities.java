package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;
import xox.labvorty.jarred_delight.init.JarredDelightBlocks;

public class JarredDelightBlockEntities {
    private static final BlockEntityType<JarBlockEntity> JAR = register(
            "jar",
            BlockEntityType.Builder.of(
                    JarBlockEntity::new,
                    JarredDelightBlocks.JAR.get()
            ).build(null)
    );

    private static <T extends BlockEntityType<?>> T register(String name, T blockEntityType) {
        return Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                blockEntityType
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightBlockEntities.JAR = () -> JAR;
    }
}
