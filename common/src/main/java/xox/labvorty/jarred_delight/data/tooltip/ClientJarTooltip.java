package xox.labvorty.jarred_delight.data.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.jarred_delight.JarredDelightMod;
import xox.labvorty.jarred_delight.blocks.entities.JarBlockEntity;
import xox.labvorty.jarred_delight.data.jar.FluidContent;
import xox.labvorty.jarred_delight.data.jar.FluidRenderInfo;
import xox.labvorty.jarred_delight.data.jar.JarInventory;
import xox.labvorty.jarred_delight.data.jar.JarTank;

public class ClientJarTooltip implements ClientTooltipComponent {
    private static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/slot");

    private static final int SLOT_WIDTH = 18;
    private static final int SLOT_HEIGHT = 20;
    private static final int SLOT_COUNT = JarBlockEntity.SLOT_COUNT;
    private static final int INVENTORY_WIDTH = SLOT_COUNT * SLOT_WIDTH;

    private static final int BAR_HEIGHT = 14;
    private static final int GAP = 3;

    private final JarInventory inventory;
    private final FluidContent fluid;

    public ClientJarTooltip(JarTooltip tooltip) {
        Minecraft minecraft = Minecraft.getInstance();

        inventory = new JarInventory(SLOT_COUNT, () -> {});
        JarTank tank = new JarTank(JarTank.CAPACITY, () -> {});

        if (minecraft.level != null) {
            inventory.load(
                    tooltip.data().getCompound("inventory"),
                    minecraft.level.registryAccess()
            );
        }

        tank.load(tooltip.data().getCompound("fluid"));
        fluid = tank.getContent();
    }

    @Override
    public int getHeight() {
        return BAR_HEIGHT + GAP + SLOT_HEIGHT + 2;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        return Math.max(
                INVENTORY_WIDTH,
                font.width(getFluidText()) + 8
        );
    }

    @Override
    public void renderImage(
            @NotNull Font font,
            int x,
            int y,
            @NotNull GuiGraphics graphics
    ) {
        renderFluidBar(graphics, font, x, y, getWidth(font));

        int slotsY = y + BAR_HEIGHT + GAP;

        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            renderSlot(
                    graphics,
                    font,
                    x + slot * SLOT_WIDTH,
                    slotsY,
                    inventory.getItem(slot)
            );
        }
    }

    private void renderSlot(
            GuiGraphics graphics,
            Font font,
            int x,
            int y,
            ItemStack stack
    ) {
        graphics.blitSprite(
                SLOT_SPRITE,
                x,
                y,
                SLOT_WIDTH,
                SLOT_HEIGHT
        );

        if (!stack.isEmpty()) {
            graphics.renderItem(stack, x + 1, y + 1);

            graphics.renderItemDecorations(
                    font,
                    stack,
                    x + 1,
                    y + 1
            );
        }
    }

    private void renderFluidBar(
            GuiGraphics graphics,
            Font font,
            int x,
            int y,
            int width
    ) {
        graphics.fill(
                x,
                y,
                x + width,
                y + BAR_HEIGHT,
                0xFF555555
        );

        graphics.fill(
                x + 1,
                y + 1,
                x + width - 1,
                y + BAR_HEIGHT - 1,
                0xFF252525
        );

        if (!fluid.isEmpty()) {
            float fraction = Mth.clamp(
                    (float) fluid.amount() / JarTank.CAPACITY,
                    0.0F,
                    1.0F
            );

            int filledWidth = Math.max(
                    1,
                    Math.round((width - 2) * fraction)
            );

            renderFluid(
                    graphics,
                    x + 1,
                    y + 1,
                    filledWidth,
                    BAR_HEIGHT - 2
            );
        }

        Component text = getFluidText();

        graphics.drawString(
                font,
                text,
                x + (width - font.width(text)) / 2,
                y + (BAR_HEIGHT - font.lineHeight) / 2 + 1,
                0xFFFFFFFF,
                true
        );
    }

    private void renderFluid(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height
    ) {
        if (fluid.isEmpty() || width <= 0 || height <= 0) {
            return;
        }

        FluidRenderInfo info = JarredDelightMod.getPlatform()
                .getFluidRenderInfo(fluid.fluid());

        if (info == null || info.textureAtlasSprite() == null) {
            return;
        }

        TextureAtlasSprite sprite = info.textureAtlasSprite();

        int tint = info.color();

        float alpha = ((tint >>> 24) & 0xFF) / 255.0F;
        float red = ((tint >> 16) & 0xFF) / 255.0F;
        float green = ((tint >> 8) & 0xFF) / 255.0F;
        float blue = (tint & 0xFF) / 255.0F;

        if (alpha <= 0.0F) {
            alpha = 1.0F;
        }

        graphics.flush();

        graphics.enableScissor(
                x,
                y,
                x + width,
                y + height
        );

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        graphics.setColor(red, green, blue, alpha);

        try {
            for (int tileX = 0; tileX < width; tileX += 16) {
                for (int tileY = 0; tileY < height; tileY += 16) {
                    graphics.blit(
                            x + tileX,
                            y + tileY,
                            0,
                            16,
                            16,
                            sprite
                    );
                }
            }

            graphics.flush();
        } finally {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.disableScissor();
            RenderSystem.disableBlend();
        }
    }

    private Component getFluidName() {
        ResourceLocation id = BuiltInRegistries.FLUID
                .getKey(fluid.fluid());

        String fluidKey = id.toLanguageKey("fluid");
        String blockKey = id.toLanguageKey("block");

        Language language = Language.getInstance();

        if (language.has(fluidKey)) {
            return Component.translatable(fluidKey);
        }

        if (language.has(blockKey)) {
            return Component.translatable(blockKey);
        }

        return Component.literal(id.getPath());
    }

    private Component getFluidText() {
        if (fluid.isEmpty()) {
            return Component.translatable(
                    "tooltip.jarred_delight.jar.empty"
            );
        }

        return Component.translatable(
                "tooltip.jarred_delight.jar.fluid_bar",
                getFluidName(),
                fluid.amount(),
                JarTank.CAPACITY
        );
    }
}