package com.tacticizm.adaptivetools.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import com.tacticizm.adaptivetools.cable.CableMenu;
import com.tacticizm.adaptivetools.cable.TransferMode;

/** Six side buttons. Click a side to select it, then click it again to cycle In, Out, and None. */
public class CableScreen extends AbstractContainerScreen<CableMenu> {
    private static final int[][] SIDES = {{41, 66}, {41, 18}, {41, 42}, {89, 42}, {17, 42}, {65, 42}};

    public CableScreen(CableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 126, 106);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int color = GuiTheme.text();
        graphics.text(this.font, this.title, 8, 6, color, false);
        graphics.text(this.font, Component.literal(face(menu.selected())), 8, 92, color, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.x() >= leftPos + 110 && event.x() < leftPos + 122 && event.y() >= topPos + 4 && event.y() < topPos + 16) {
            GuiTheme.toggle();
            return true;
        }
        for (int i = 0; i < SIDES.length; i++) {
            int x = leftPos + SIDES[i][0];
            int y = topPos + SIDES[i][1];
            if (event.x() >= x && event.x() < x + 20 && event.y() >= y && event.y() < y + 20) {
                click(i);
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    private void click(int face) {
        if (this.minecraft == null || this.minecraft.gameMode == null) {
            return;
        }
        if (menu.selected() != Direction.from3DDataValue(face)) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, face);
            return;
        }
        int next = switch (menu.itemMode()) {
            case DISABLED -> 1;
            case SEND -> 2;
            case RECEIVE -> 0;
        };
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, CableMenu.ITEM_MODE_BASE + next);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Identifier texture = GuiTheme.gui("cable_config");
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, 126, 106, 256, 256);
        for (int i = 0; i < SIDES.length; i++) {
            boolean selected = menu.selected() == Direction.from3DDataValue(i);
            int buttonU = selected ? 172 : 128;
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + SIDES[i][0], this.topPos + SIDES[i][1], buttonU, 0, 20, 20, 256, 256);
            int stateU = selected ? stateU() : 176;
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + SIDES[i][0] + 4, this.topPos + SIDES[i][1] + 4, stateU, 22, 13, 13, 256, 256);
        }
        Identifier widgets = GuiTheme.gui("widgets");
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, this.leftPos + 110, this.topPos + 4, GuiTheme.dark() ? 12 : 0, 0, 12, 12, 256, 256);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private int stateU() {
        if (menu.disconnected()) {
            return 176;
        }
        if (menu.power() && menu.itemMode() == TransferMode.DISABLED) {
            return 160;
        }
        return switch (menu.itemMode()) {
            case SEND -> 144;
            case RECEIVE -> 128;
            case DISABLED -> 176;
        };
    }

    private static String face(Direction direction) {
        return switch (direction) {
            case DOWN -> "Down";
            case UP -> "Up";
            case NORTH -> "North";
            case SOUTH -> "South";
            case WEST -> "West";
            case EAST -> "East";
        };
    }
}
