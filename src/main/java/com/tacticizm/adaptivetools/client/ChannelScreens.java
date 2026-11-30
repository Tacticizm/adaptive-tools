package com.tacticizm.adaptivetools.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import com.tacticizm.adaptivetools.wireless.ChannelKind;
import com.tacticizm.adaptivetools.wireless.WirelessMessages;

/** Channel list and the create-channel screen. Both use the text-free sheets. */
public final class ChannelScreens {
    public static List<Line> lines = List.of();
    public static BlockPos pos = BlockPos.ZERO;
    public static boolean carried;

    private ChannelScreens() {}

    public static void accept(String body) {
        String[] rows = body.split("\n", -1);
        carried = rows.length > 0 && "carried".equals(rows[0]);
        if (rows.length > 1) {
            String[] xyz = rows[1].split(",");
            if (xyz.length == 3) {
                pos = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
            }
        }
        List<Line> parsed = new ArrayList<>();
        for (int i = 2; i < rows.length; i++) {
            if (rows[i].isEmpty()) {
                continue;
            }
            String[] parts = rows[i].split("\\|", -1);
            if (parts.length >= 4) {
                long energy = parts.length > 4 ? Long.parseLong(parts[4]) : 0;
                long max = parts.length > 5 ? Long.parseLong(parts[5]) : 0;
                int inbound = parts.length > 6 ? Integer.parseInt(parts[6]) : 0;
                int outbound = parts.length > 7 ? Integer.parseInt(parts[7]) : 0;
                int gates = parts.length > 8 ? Integer.parseInt(parts[8]) : 0;
                boolean open = parts.length > 9 && "1".equals(parts[9]);
                parsed.add(new Line(parts[0], parts[1], parts[2], ChannelKind.byOrdinal(Integer.parseInt(parts[3])), energy, max, inbound, outbound, gates, open));
            }
        }
        lines = parsed;
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.screen instanceof ChannelListScreen) && !(minecraft.screen instanceof CreateChannelScreen)) {
            minecraft.setScreen(new ChannelListScreen());
        }
    }

    public record Line(String id, String name, String owner, ChannelKind kind, long energy, long max, int inbound, int outbound, int gates, boolean open) {}

    public static final class ChannelListScreen extends Screen {
        private int selected;
        private int scroll;
        private boolean confirmDelete;

        public ChannelListScreen() {
            super(Component.literal("Channels"));
        }

        @Override
        protected void init() {
            int left = (this.width - 176) / 2;
            int top = (this.height - 182) / 2;
            addRenderableWidget(Button.builder(Component.literal(confirmDelete ? "Confirm" : "Select"), button -> {
                if (confirmDelete) {
                    delete();
                } else {
                    select();
                }
            }).bounds(left + 7, top + 155, 80, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Create"), button -> this.minecraft.setScreen(new CreateChannelScreen())).bounds(left + 89, top + 155, 80, 20).build());
        }

        private void select() {
            if (lines.isEmpty()) {
                return;
            }
            Line line = lines.get(Math.min(selected, lines.size() - 1));
            ClientPacketDistributor.sendToServer(new WirelessMessages.AssignChannelPayload(line.id, pos, carried, InteractionHand.MAIN_HAND));
            onClose();
        }

        private void delete() {
            if (lines.isEmpty()) {
                return;
            }
            if (!confirmDelete) {
                confirmDelete = true;
                rebuildWidgets();
                return;
            }
            Line line = lines.get(Math.min(selected, lines.size() - 1));
            ClientPacketDistributor.sendToServer(new WirelessMessages.DeleteChannelPayload(line.id, true));
            onClose();
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
            int left = (this.width - 176) / 2;
            int top = (this.height - 182) / 2;
            if (event.x() >= left + 160 && event.x() < left + 172 && event.y() >= top + 4 && event.y() < top + 16) {
                GuiTheme.toggle();
                return true;
            }
            if (event.x() >= left + 8 && event.x() <= left + 152 && event.y() >= top + 18 && event.y() < top + 150) {
                int row = (int) ((event.y() - (top + 18)) / 22);
                selected = scroll + row;
                return true;
            }
            return super.mouseClicked(event, doubled);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
            int max = Math.max(0, lines.size() - 6);
            scroll = (int) Math.max(0, Math.min(max, scroll - scrollY));
            return true;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int left = (this.width - 176) / 2;
            int top = (this.height - 182) / 2;
            Identifier texture = GuiTheme.container("wireless_energy_transmitter_channels");
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left, top, 0.0F, 0.0F, 176, 182, 256, 256);
            int color = GuiTheme.text();
            graphics.text(this.font, Component.literal("Channels"), left + 8, top + 6, color, false);
            int hover = -1;
            if (mouseX >= left + 8 && mouseX <= left + 152 && mouseY >= top + 18 && mouseY < top + 150) {
                hover = (int) ((mouseY - (top + 18)) / 22);
            }
            for (int i = 0; i < 6; i++) {
                int index = scroll + i;
                if (index >= lines.size()) {
                    break;
                }
                Line line = lines.get(index);
                int rowU = index == selected ? 228 : i == hover ? 206 : 184;
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + 8, top + 18 + i * 22, 0, rowU, 144, 22, 256, 256);
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + 13, top + 31 + i * 22, 176, 20, 60, 6, 256, 256);
                int fill = line.max <= 0 ? 0 : (int) Math.min(58, 58 * line.energy / line.max);
                if (fill > 0) {
                    graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + 14, top + 32 + i * 22, 176, 28, fill, 4, 256, 256);
                }
                graphics.text(this.font, Component.literal(line.name), left + 13, top + 21 + i * 22, color, false);
                String status = com.tacticizm.adaptivetools.EnergyText.compact(line.energy) + "/" + com.tacticizm.adaptivetools.EnergyText.compact(line.max)
                        + "  " + line.gates + "  " + (line.open ? "Public" : "Private");
                graphics.text(this.font, Component.literal(status), left + 78, top + 30 + i * 22, color, false);
            }
            Identifier widgets = GuiTheme.gui("widgets");
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + 160, top + 4, GuiTheme.dark() ? 12 : 0, 0, 12, 12, 256, 256);
            for (var renderable : this.renderables) {
                renderable.extractRenderState(graphics, mouseX, mouseY, partialTick);
            }
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }

    public static final class CreateChannelScreen extends Screen {
        private EditBox name;
        private ChannelKind kind = ChannelKind.POWER;
        private boolean open;

        public CreateChannelScreen() {
            super(Component.literal("Create Channel"));
        }

        @Override
        protected void init() {
            int left = (this.width - 176) / 2;
            int top = (this.height - 98) / 2;
            name = new EditBox(this.font, left + 8, top + 19, 160, 14, Component.literal("Name"));
            name.setMaxLength(32);
            name.setTextColor(GuiTheme.text());
            addRenderableWidget(name);
            addRenderableWidget(Button.builder(Component.literal("Create"), button -> {
                ClientPacketDistributor.sendToServer(new WirelessMessages.CreateChannelPayload(name.getValue(), kind.ordinal(), pos, carried, open));
                onClose();
            }).bounds(left + 7, top + 70, 78, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose()).bounds(left + 91, top + 70, 78, 20).build());
        }

        @Override
        public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
            int left = (this.width - 176) / 2;
            int top = (this.height - 98) / 2;
            if (event.x() >= left + 7 && event.x() < left + 27 && event.y() >= top + 40 && event.y() < top + 60) {
                open = !open;
                return true;
            }
            if (event.x() >= left + 160 && event.x() < left + 172 && event.y() >= top + 4 && event.y() < top + 16) {
                GuiTheme.toggle();
                return true;
            }
            return super.mouseClicked(event, doubled);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int left = (this.width - 176) / 2;
            int top = (this.height - 98) / 2;
            Identifier texture = GuiTheme.container("wireless_energy_transmitter_create_channel");
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left, top, 0.0F, 0.0F, 176, 98, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + 7, top + 40, 176, open ? 22 : 0, 20, 20, 256, 256);
            int color = GuiTheme.text();
            graphics.text(this.font, Component.literal("Create Channel"), left + 8, top + 6, color, false);
            graphics.text(this.font, Component.literal(open ? "Public" : "Private"), left + 32, top + 46, color, false);
            Identifier widgets = GuiTheme.gui("widgets");
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + 160, top + 4, GuiTheme.dark() ? 12 : 0, 0, 12, 12, 256, 256);
            for (var renderable : this.renderables) {
                renderable.extractRenderState(graphics, mouseX, mouseY, partialTick);
            }
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
