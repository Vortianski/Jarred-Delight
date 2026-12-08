package xox.labvorty.jarred_delight.renderers.utilities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.data.jar.FluidContent;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;
import xox.labvorty.jarred_delight.data.jar.JarTank;

public final class JarFluidCubeRenderer {
    private static final float MIN_X = 0.2F;
    private static final float MAX_X = 0.8F;
    private static final float MIN_Z = 0.2F;
    private static final float MAX_Z = 0.8F;
    private static final float FLUID_BASE_Y = 0.05F;
    private static final float FLUID_MAX_HEIGHT = 0.8125F;

    public static void render(FluidContent content, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (content.isEmpty()) {
            return;
        }

        FluidRenderInfo info = JarredDelightMod.getPlatform().getFluidRenderInfo(content.fluid());
        if (info == null) {
            return;
        }

        float heightFraction = Mth.clamp((float) content.amount() / JarTank.CAPACITY, 0.0F, 1.0F);
        float bottomY = FLUID_BASE_Y;
        float topY = FLUID_BASE_Y + FLUID_MAX_HEIGHT * heightFraction;

        int tint = info.color();
        float alpha = ((tint >> 24) & 0xFF) / 255F;
        float red = ((tint >> 16) & 0xFF) / 255F;
        float green = ((tint >> 8) & 0xFF) / 255F;
        float blue = (tint & 0xFF) / 255F;
        if (alpha <= 0F) {
            alpha = 1F;
        }

        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));

        renderCube(
                buffer, poseStack.last(),
                MIN_X, bottomY, MIN_Z,
                MAX_X, topY, MAX_Z,
                info.textureAtlasSprite(),
                red, green, blue, alpha,
                packedLight
        );
    }

    private static void renderCube(
            VertexConsumer buffer, PoseStack.Pose pose,
            float minX, float minY, float minZ,
            float maxX, float maxY, float maxZ,
            TextureAtlasSprite sprite,
            float red, float green, float blue, float alpha,
            int packedLight
    ) {
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        quad(buffer, pose,
                minX, maxY, minZ, u0, v0,
                minX, maxY, maxZ, u0, v1,
                maxX, maxY, maxZ, u1, v1,
                maxX, maxY, minZ, u1, v0,
                0.0F, 1.0F, 0.0F,
                red, green, blue, alpha, packedLight);

        quad(buffer, pose,
                minX, minY, minZ, u0, v0,
                maxX, minY, minZ, u1, v0,
                maxX, minY, maxZ, u1, v1,
                minX, minY, maxZ, u0, v1,
                0.0F, -1.0F, 0.0F,
                red, green, blue, alpha, packedLight);

        quad(buffer, pose,
                minX, minY, minZ, u0, v1,
                minX, maxY, minZ, u0, v0,
                maxX, maxY, minZ, u1, v0,
                maxX, minY, minZ, u1, v1,
                0.0F, 0.0F, -1.0F,
                red, green, blue, alpha, packedLight);

        quad(buffer, pose,
                maxX, minY, maxZ, u0, v1,
                maxX, maxY, maxZ, u0, v0,
                minX, maxY, maxZ, u1, v0,
                minX, minY, maxZ, u1, v1,
                0.0F, 0.0F, 1.0F,
                red, green, blue, alpha, packedLight);

        quad(buffer, pose,
                minX, minY, maxZ, u0, v1,
                minX, maxY, maxZ, u0, v0,
                minX, maxY, minZ, u1, v0,
                minX, minY, minZ, u1, v1,
                -1.0F, 0.0F, 0.0F,
                red, green, blue, alpha, packedLight);

        quad(buffer, pose,
                maxX, minY, minZ, u0, v1,
                maxX, maxY, minZ, u0, v0,
                maxX, maxY, maxZ, u1, v0,
                maxX, minY, maxZ, u1, v1,
                1.0F, 0.0F, 0.0F,
                red, green, blue, alpha, packedLight);
    }

    private static void quad(
            VertexConsumer buffer, PoseStack.Pose pose,
            float x0, float y0, float z0, float u0, float v0,
            float x1, float y1, float z1, float u1, float v1,
            float x2, float y2, float z2, float u2, float v2,
            float x3, float y3, float z3, float u3, float v3,
            float nx, float ny, float nz,
            float r, float g, float b, float a,
            int packedLight
    ) {
        putVertex(buffer, pose, x0, y0, z0, u0, v0, r, g, b, a, packedLight, nx, ny, nz);
        putVertex(buffer, pose, x1, y1, z1, u1, v1, r, g, b, a, packedLight, nx, ny, nz);
        putVertex(buffer, pose, x2, y2, z2, u2, v2, r, g, b, a, packedLight, nx, ny, nz);
        putVertex(buffer, pose, x3, y3, z3, u3, v3, r, g, b, a, packedLight, nx, ny, nz);
    }

    private static void putVertex(
            VertexConsumer buffer,
            PoseStack.Pose pose,
            float x, float y, float z,
            float u, float v,
            float r, float g, float b, float a,
            int packedLight,
            float nx, float ny, float nz
    ) {
        buffer.addVertex(pose, x, y, z)
                .setColor(r, g, b, a)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, nx, ny, nz);
    }
}