package xox.labvorty.jarred_delight.neoforge.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.blocks.JarBlock;
import xox.labvorty.jarred_delight.blocks.SaltBagBlock;

public class JarredDelightBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.createBlocks(JarredDelightMod.MOD_ID);
    private static final DeferredHolder<Block, JarBlock> JAR = BLOCKS.register(
            "jar",
            () -> new JarBlock(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.GLASS)
                            .strength(0.3f)
                            .isSuffocating((blockState, blockGetter, blockPos) -> false)
                            .isViewBlocking((blockState, blockGetter, blockPos) -> false)
                            .isValidSpawn((blockState, blockGetter, blockPos, entityType) -> false)
                            .mapColor(MapColor.COLOR_BROWN)
            )
    );
    private static final DeferredHolder<Block, Block> SALT_BLOCK = BLOCKS.register(
            "salt_block",
            () -> new Block(
                    BlockBehaviour.Properties.of()
                            .sound(SoundType.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .strength(1.5f, 6.0f)
            )
    );
    private static final DeferredHolder<Block, Block> SALT_BAG = BLOCKS.register(
            "salt_bag",
            SaltBagBlock::new
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        xox.labvorty.jarred_delight.init.JarredDelightBlocks.JAR = JAR;
        xox.labvorty.jarred_delight.init.JarredDelightBlocks.SALT_BLOCK = SALT_BLOCK;
        xox.labvorty.jarred_delight.init.JarredDelightBlocks.SALT_BAG = SALT_BAG;
    }
}
