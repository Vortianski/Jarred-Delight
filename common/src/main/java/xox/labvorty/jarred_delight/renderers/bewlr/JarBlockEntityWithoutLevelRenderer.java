package xox.labvorty.jarred_delight.renderers.bewlr;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;
import xox.labvorty.jarred_delight.data.jar.JarInventory;
import xox.labvorty.jarred_delight.data.jar.JarTank;
import xox.labvorty.jarred_delight.renderers.utilities.JarFluidCubeRenderer;

public class JarBlockEntityWithoutLevelRenderer {
    private static final Direction RENDER_FACING = Direction.NORTH;

    public static void renderByItem(
            @NotNull ItemStack itemStack,
            @NotNull ItemDisplayContext displayContext,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource multiBufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Level level = Minecraft.getInstance().level;

        JarInventory inventory = new JarInventory(JarBlockEntity.SLOT_COUNT, null);
        JarTank tank = new JarTank(JarTank.CAPACITY, null);

        CompoundTag tag = itemStack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();

        if (!tag.isEmpty() && level != null) {
            HolderLookup.Provider registries = level.registryAccess();
            if (tag.contains("inventory")) {
                inventory.load(tag.getCompound("inventory"), registries);
            }
            if (tag.contains("fluid")) {
                tank.load(tag.getCompound("fluid"));
            }
        }

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();

        poseStack.pushPose();
        JarFluidCubeRenderer.render(tank.getContent(), poseStack, multiBufferSource, packedLight);
        renderItems(inventory, level, itemRenderer, poseStack, multiBufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private static void renderItems(
            JarInventory inventory,
            Level level,
            ItemRenderer itemRenderer,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockPos seedPos = BlockPos.ZERO;
        int posSeed = (int) seedPos.asLong();

        int layer = 0;
        float offset = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack itemStack = inventory.getItem(slot);
            if (itemStack.isEmpty()) {
                continue;
            }

            poseStack.pushPose();

            boolean isBlockItem = itemRenderer
                    .getModel(itemStack, level, null, 0)
                    .isGui3d();

            if (isBlockItem) {
                offset += renderBlock(poseStack, RENDER_FACING, layer, seedPos, offset);
            } else {
                offset += renderItemLayingDown(poseStack, RENDER_FACING, layer, seedPos, offset);
            }

            itemRenderer.renderStatic(
                    itemStack,
                    ItemDisplayContext.FIXED,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    bufferSource,
                    level,
                    posSeed + slot
            );

            poseStack.popPose();
            layer++;
        }
    }

    private static float renderItemLayingDown(PoseStack poseStack, Direction direction, int layer, BlockPos blockPos, float offset) {
        RandomSource random = RandomSource.create(blockPos.asLong() + layer * 31L);

        double offsetX = (random.nextDouble() - 0.5) * 0.04;
        double offsetZ = (random.nextDouble() - 0.5) * 0.04;
        float yaw = (random.nextFloat() - 0.5F) * 30.0F;

        poseStack.translate(0.5D + offsetX, 0.08f + offset, 0.5D + offsetZ);

        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot() + yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));

        poseStack.scale(0.55F, 0.55F, 0.55F);

        return 0.05f;
    }

    private static float renderBlock(PoseStack poseStack, Direction direction, int layer, BlockPos blockPos, float offset) {
        RandomSource random = RandomSource.create(blockPos.asLong() + layer);

        double offsetX = (random.nextBoolean() ? -1 : 1) * (0.0125 + random.nextDouble() * 0.0125);
        double offsetZ = (random.nextBoolean() ? -1 : 1) * (0.0125 + random.nextDouble() * 0.0125);

        poseStack.translate(
                0.5D + offsetX,
                0.08f + offset + 0.07,
                0.5D + offsetZ
        );

        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
        poseStack.scale(0.3F, 0.3F, 0.3F);

        return 0.15f;
    }
}