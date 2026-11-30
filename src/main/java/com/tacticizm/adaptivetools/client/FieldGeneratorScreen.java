package com.tacticizm.adaptivetools.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import com.tacticizm.adaptivetools.wireless.FieldGeneratorMenu;

/** Field generator screen: range, energy bar, and power. Theme follows the player's client preference. */
public class FieldGeneratorScreen extends AbstractContainerScreen<FieldGeneratorMenu> {
    public FieldGeneratorScreen(FieldGeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        this.inventoryLabelY = 72;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int color = GuiTheme.text();
        graphics.text(this.font, this.title, 8, 6, color, false);
        graphics.text(this.font, Component.literal("Inventory"), 8, 72, color, false);
        graphics.text(this.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.perTick(menu.rate())), 28, 22, color, false);
        graphics.text(this.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.fe(menu.energy()) + " / " + com.tacticizm.adaptivetools.EnergyText.fe(menu.capacity())), 8, 56, color, false);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
        if (hit(event, 160, 4, 12, 12)) {
            GuiTheme.toggle();
            return true;
        }
        if (hit(event, 7, 18, 16, 16) && menu.advanced()) {
            return press(FieldGeneratorMenu.HOTBAR);
        }
        if (hit(event, 73, 18, 16, 16) && menu.advanced()) {
            return press(FieldGeneratorMenu.MAIN);
        }
        if (hit(event, 149, 16, 20, 20)) {
            return press(FieldGeneratorMenu.TOGGLE);
        }
        return super.mouseClicked(event, doubled);
    }

    private boolean hit(net.minecraft.client.input.MouseButtonEvent event, int x, int y, int w, int h) {
        return event.x() >= leftPos + x && event.x() < leftPos + x + w && event.y() >= topPos + y && event.y() < topPos + y + h;
    }

    private boolean press(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Identifier texture = GuiTheme.container("field_generator");
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, 176, 166, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 7, this.topPos + 18, 176, 0, 16, 16, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 73, this.topPos + 18, 176, 18, 16, 16, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 149, this.topPos + 16, 176, menu.on() ? 58 : 36, 20, 20, 256, 256);
        int width = menu.capacity() <= 0 ? 0 : (int) (160L * menu.energy() / menu.capacity());
        if (width > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 8, this.topPos + 41, 0, 168, width, 12, 256, 256);
        }
        Identifier widgets = GuiTheme.gui("widgets");
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, this.leftPos + 160, this.topPos + 4, GuiTheme.dark() ? 12 : 0, 0, 12, 12, 256, 256);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
