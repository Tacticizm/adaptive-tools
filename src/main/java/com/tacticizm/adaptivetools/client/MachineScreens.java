package com.tacticizm.adaptivetools.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import com.tacticizm.adaptivetools.wireless.GeneratorMenu;
import com.tacticizm.adaptivetools.wireless.ReceiverBlockEntity;
import com.tacticizm.adaptivetools.wireless.ReceiverMenu;
import com.tacticizm.adaptivetools.wireless.TransmitterMenu;

final class MachineScreens {
    private MachineScreens() {}

    static final class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
        GeneratorScreen(GeneratorMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title, 176, 166);
            this.inventoryLabelY = 72;
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            int color = menu.dark() ? 0xFFE8E8E8 : 0xFF404040;
            graphics.text(this.font, this.title, 8, 6, color, false);
            graphics.text(this.font, Component.literal("Inventory"), 8, 72, color, false);
            graphics.text(this.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.perTick(1000)), 8, 20, color, false);
            graphics.text(this.font, Component.literal(menu.burn() > 0 ? "Burning" : "Idle"), 8, 32, color, false);
            graphics.text(this.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.fe(menu.energy())), 80, 32, color, false);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
            if (event.x() >= this.leftPos + 160 && event.x() < this.leftPos + 172 && event.y() >= this.topPos + 4 && event.y() < this.topPos + 16) {
                if (this.minecraft != null && this.minecraft.gameMode != null) {
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, GeneratorMenu.THEME);
                }
                return true;
            }
            return super.mouseClicked(event, doubled);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Identifier texture = Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/container/base_generator_" + (menu.dark() ? "dark" : "light") + ".png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, 176, 166, 256, 256);
            int filled = menu.capacity() <= 0 ? 0 : (int) (52L * menu.energy() / menu.capacity());
            if (filled > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 151, this.topPos + 17 + (52 - filled), 192, 52 - filled, 16, filled, 256, 256);
            }
            int flame = menu.burn() <= 0 ? 0 : Math.min(14, Math.max(1, 14 * menu.burn() / Math.max(1, menu.burnTotal())));
            if (flame > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 56, this.topPos + 36 + (14 - flame), 176, 14 - flame, 14, flame, 256, 256);
            }
            Identifier widgets = Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/widgets_" + (menu.dark() ? "dark" : "light") + ".png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, this.leftPos + 160, this.topPos + 4, menu.dark() ? 12 : 0, 0, 12, 12, 256, 256);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
    }

    static final class TransmitterScreen extends AbstractContainerScreen<TransmitterMenu> {
        TransmitterScreen(TransmitterMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title, 176, 166);
            this.inventoryLabelY = 72;
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            int color = menu.dark() ? 0xFFE8E8E8 : 0xFF404040;
            graphics.text(this.font, this.title, 8, 6, color, false);
            graphics.text(this.font, Component.literal("Inventory"), 8, 72, color, false);
            graphics.text(this.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.fe(menu.energy()) + " / " + com.tacticizm.adaptivetools.EnergyText.fe(menu.capacity())), 8, 34, color, false);
            graphics.text(this.font, Component.literal("In " + com.tacticizm.adaptivetools.EnergyText.perTick(menu.inbound()) + "  Out " + com.tacticizm.adaptivetools.EnergyText.perTick(menu.outbound())), 8, 46, color, false);
            graphics.text(this.font, Component.literal("Gates " + menu.gates() + "  " + (menu.openChannel() ? "Public" : "Private")), 8, 58, color, false);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
            if (hit(event, 160, 4, 12, 12)) {
                return press(TransmitterMenu.THEME);
            }
            if (hit(event, 140, 54, 28, 14)) {
                return press(TransmitterMenu.OPEN_CHANNELS);
            }
            return super.mouseClicked(event, doubled);
        }

        private boolean hit(net.minecraft.client.input.MouseButtonEvent event, int x, int y, int w, int h) {
            return event.x() >= this.leftPos + x && event.x() < this.leftPos + x + w && event.y() >= this.topPos + y && event.y() < this.topPos + y + h;
        }

        private boolean press(int id) {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
            }
            return true;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Identifier texture = Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/container/wireless_energy_transmitter_" + (menu.dark() ? "dark" : "light") + ".png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, 176, 166, 256, 256);
            int width = menu.capacity() <= 0 ? 0 : (int) (160L * menu.energy() / menu.capacity());
            if (width > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 8, this.topPos + 17, 0, 168, width, 12, 256, 256);
            }
            Identifier widgets = Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/widgets_" + (menu.dark() ? "dark" : "light") + ".png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, this.leftPos + 160, this.topPos + 4, menu.dark() ? 12 : 0, 0, 12, 12, 256, 256);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
    }

    static final class ReceiverScreen extends AbstractContainerScreen<ReceiverMenu> {
        ReceiverScreen(ReceiverMenu menu, Inventory inventory, Component title) {
            super(menu, inventory, title, 176, 88);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            int color = menu.dark() ? 0xFFE8E8E8 : 0xFF404040;
            graphics.text(this.font, this.title, 8, 6, color, false);
            String name = menu.channelName().isBlank() ? "No channel" : menu.channelName();
            graphics.text(this.font, Component.literal(name), 25, 22, color, false);
            graphics.text(this.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.perTick(menu.speed())), 10, 41, color, false);
            graphics.text(this.font, Component.literal(ReceiverBlockEntity.PowerMode.byOrdinal(menu.powerMode()).name()), 8, 64, color, false);
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
            if (hit(event, 160, 4, 12, 12)) {
                return press(ReceiverMenu.THEME);
            }
            if (hit(event, 7, 18, 12, 16) || hit(event, 157, 18, 12, 16) || hit(event, 21, 18, 134, 16)) {
                return press(ReceiverMenu.OPEN_CHANNELS);
            }
            if (hit(event, 149, 58, 20, 20)) {
                return press(ReceiverMenu.CYCLE_POWER);
            }
            return super.mouseClicked(event, doubled);
        }

        private boolean hit(net.minecraft.client.input.MouseButtonEvent event, int x, int y, int w, int h) {
            return event.x() >= this.leftPos + x && event.x() < this.leftPos + x + w && event.y() >= this.topPos + y && event.y() < this.topPos + y + h;
        }

        private boolean press(int id) {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
            }
            return true;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean dark = menu.dark();
            Identifier texture = Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/container/machine_receiver_" + (dark ? "dark" : "light") + ".png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, 176, 88, 256, 256);
            int mode = menu.powerMode();
            int v = mode == 1 ? 18 : mode == 2 ? 62 : 40;
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 149, this.topPos + 58, 176, v, 20, 20, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 7, this.topPos + 18, 176, 0, 12, 16, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 157, this.topPos + 18, 204, 0, 12, 16, 256, 256);
            Identifier widgets = Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/widgets_" + (dark ? "dark" : "light") + ".png");
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, this.leftPos + 160, this.topPos + 4, dark ? 12 : 0, 0, 12, 12, 256, 256);
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
    }
}
