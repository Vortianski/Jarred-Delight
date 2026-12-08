package xox.labvorty.jarred_delight.fabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.blocks.JarBlock;
import xox.labvorty.jarred_delight.blocks.SaltBagBlock;

public class JarredDelightBlocks {
    private static final JarBlock JAR = register(
            "jar",
            new JarBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.GLASS)
                            .strength(0.3f)
                            .isSuffocating(Blocks::never)
                            .isViewBlocking(Blocks::never)
                            .isValidSpawn(Blocks::never)
                            .mapColor(MapColor.COLOR_BROWN)
            )
    );
    private static final Block SALT_BLOCK = register(
            "salt_block",
            new Block(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .strength(1.5f, 6.0f)
            )
    );
    private static final Block SALT_BAG = register(
            "salt_bag",
            new SaltBagBlock()
    );

    private static <T extends Block> T register(String name, T block) {
        return Registry.register(
                BuiltInRegistries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(JarredDelightMod.MOD_ID, name),
                block
        );
    }

    public static void register() {
        xox.labvorty.jarred_delight.init.JarredDelightBlocks.JAR = () -> JAR;
        xox.labvorty.jarred_delight.init.JarredDelightBlocks.SALT_BLOCK = () -> SALT_BLOCK;
        xox.labvorty.jarred_delight.init.JarredDelightBlocks.SALT_BAG = () -> SALT_BAG;
    }
}
