package com.fan.tetomod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class TetoScreen extends Screen {
    private static final ResourceLocation PANEL = new ResourceLocation(TetoMod.ID, "textures/gui/companion.png");
    private static final int W = 200, H = 140;
    private final TetoEntity pet;

    private TetoScreen(TetoEntity pet) {
        super(pet.getDisplayName());
        this.pet = pet;
    }

    public static void open(TetoEntity pet) {
        Minecraft.getInstance().setScreen(new TetoScreen(pet));
    }

    @Override
    protected void init() {
        int x = (width - W) / 2 + 92, y = (height - H) / 2;
        addRenderableWidget(new RedButton(x, y + 58, Component.translatable("gui.tetomod.sit"), 0));
        addRenderableWidget(new RedButton(x, y + 82, Component.translatable("gui.tetomod.come"), 1));
        addRenderableWidget(new RedButton(x, y + 106, Component.translatable("gui.tetomod.cheer"), 2));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        int x = (width - W) / 2, y = (height - H) / 2;
        g.blit(PANEL, x, y, 0, 0, W, H);
        g.drawCenteredString(font, title, x + W / 2, y + 8, 0xFFFFFF);

        int bar = (int) (96 * Math.max(0, Math.min(1, pet.getHealth() / pet.getMaxHealth())));
        g.drawString(font, Component.translatable("gui.tetomod.health", (int) pet.getHealth(), (int) pet.getMaxHealth()),
            x + 92, y + 28, 0x5C1022, false);
        g.fill(x + 92, y + 40, x + 190, y + 50, 0xFF5C1022);
        g.fill(x + 93, y + 41, x + 93 + bar, y + 49, 0xFFD23A54);

        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 45, y + 120, 40,
            x + 45 - mouseX, y + 55 - mouseY, pet);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public void tick() {
        if (!pet.isAlive() || minecraft.player.distanceToSqr(pet) > 100) onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private class RedButton extends AbstractButton {
        private final int action;

        RedButton(int x, int y, Component label, int action) {
            super(x, y, 98, 20, label);
            this.action = action;
        }

        @Override
        public void onPress() {
            Net.CHANNEL.sendToServer(new Net.Action(pet.getId(), action));
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            int x = getX(), y = getY();
            g.fill(x, y, x + width, y + height, 0xFF5C1022);
            g.fill(x + 1, y + 1, x + width - 1, y + height - 1, isHoveredOrFocused() ? 0xFFEC6478 : 0xFFB02640);
            g.fill(x + 2, y + 2, x + width - 2, y + 3, 0x66FFFFFF);
            g.drawCenteredString(font, getMessage(), x + width / 2, y + 6, 0xFFFFFF);
        }

        @Override
        public void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }
}
