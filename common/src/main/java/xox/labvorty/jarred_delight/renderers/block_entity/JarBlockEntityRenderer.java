package xox.labvorty.jarred_delight.renderers.block_entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.blocks.JarBlock;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;
import xox.labvorty.jarred_delight.renderers.utilities.JarFluidCubeRenderer;

public class JarBlockEntityRenderer implements BlockEntityRenderer<JarBlockEntity> {
    private final ItemRenderer itemRenderer;

    public JarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            @NotNull JarBlockEntity jarBlockEntity,
            float partialTicks,
            @NotNull PoseStack poseStack,
            @NotNull MultiBufferSource multiBufferSource,
            int packedLight,
            int packedOverlay
    ) {
        JarFluidCubeRenderer.render(jarBlockEntity.getFluid(), poseStack, multiBufferSource, packedLight);
        renderItems(jarBlockEntity, poseStack, multiBufferSource, packedLight, packedOverlay);
    }

    private void renderItems(
            JarBlockEntity jarBlockEntity,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Direction direction = jarBlockEntity.getBlockState().getValue(JarBlock.FACING).getOpposite();
        BlockPos blockPos = jarBlockEntity.getBlockPos();
        int posSeed = (int) blockPos.asLong();

        int layer = 0;
        float offset = 0;
        for (int slot = 0; slot < JarBlockEntity.SLOT_COUNT; slot++) {
            ItemStack itemStack = jarBlockEntity.getStackInSlot(slot);
            if (itemStack.isEmpty()) {
                continue;
            }

            poseStack.pushPose();

            boolean isBlockItem = itemRenderer
                    .getModel(itemStack, jarBlockEntity.getLevel(), null, 0)
                    .isGui3d();

            if (isBlockItem) {
                offset += renderBlock(poseStack, direction, layer, blockPos, offset);
            } else {
                offset += renderItemLayingDown(poseStack, direction, layer, blockPos, offset);
            }

            itemRenderer.renderStatic(
                    itemStack,
                    ItemDisplayContext.FIXED,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    bufferSource,
                    jarBlockEntity.getLevel(),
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

    private float renderBlock(PoseStack poseStack, Direction direction, int layer, BlockPos blockPos, float offset) {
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