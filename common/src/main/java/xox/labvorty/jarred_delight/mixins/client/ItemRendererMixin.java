package xox.labvorty.jarred_delight.mixins.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.jarred_delight.init.JarredDelightItems;
import xox.labvorty.jarred_delight.renderers.bewlr.JarBlockEntityWithoutLevelRenderer;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
    /**
     * This method is required to properly render jar contents when its held as an item
     */
    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void jarred_delight$renderAdditional(
            ItemStack itemStack,
            ItemDisplayContext itemDisplayContext,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight,
            int packedOverlay,
            BakedModel bakedModel,
            CallbackInfo ci
    ) {
        if (itemStack.getItem() == JarredDelightItems.JAR.get()) {
            poseStack.pushPose();
            jarred_delight$applyTransform(bakedModel, itemDisplayContext, poseStack, leftHand);
            poseStack.translate(-0.5D, -0.5D, -0.5D);

            JarBlockEntityWithoutLevelRenderer.renderByItem(itemStack, itemDisplayContext, poseStack, multiBufferSource, packedLight, packedOverlay);

            poseStack.popPose();
        }
    }

    @Unique
    private void jarred_delight$applyTransform(
            BakedModel bakedModel,
            ItemDisplayContext itemDisplayContext,
            PoseStack poseStack,
            boolean leftHand
    ) {
        bakedModel.getTransforms().getTransform(itemDisplayContext).apply(leftHand, poseStack);
    }
}
