package com.tacticizm.adaptivetools.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import com.tacticizm.adaptivetools.AdaptiveArmorItem;
import com.tacticizm.adaptivetools.ModEnergy;
import com.tacticizm.adaptivetools.ToolSettings;

/** Small energy readout, drawn only while the Flux chest is gliding or the Ender chest is flying. */
public final class FlightHud {
    private FlightHud() {}

    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof AdaptiveArmorItem armor)) {
            return;
        }
        ToolSettings settings = ToolSettings.of(chest, armor.tier());
        boolean gliding = player.isFallFlying() && armor.canElytra() && settings.elytra();
        boolean flying = player.getAbilities().flying && armor.canFly() && settings.flight();
        if (!gliding && !flying) {
            return;
        }
        int capacity = armor.tier().energyCapacity();
        int stored = ModEnergy.getStored(chest);
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        int x = width / 2 - 41;
        int y = height - 54;
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        Identifier bar = GuiTheme.gui("hud_energy_bar");
        graphics.blit(RenderPipelines.GUI_TEXTURED, bar, x, y, 0.0F, 0.0F, 82, 7, 256, 256);
        int fill = capacity <= 0 ? 0 : stored * 80 / capacity;
        if (fill > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, bar, x + 1, y + 1, 0.0F, 8.0F, fill, 5, 256, 256);
        }
        graphics.text(minecraft.font, Component.literal(com.tacticizm.adaptivetools.EnergyText.fe(stored)), x + 86, y, GuiTheme.text(), false);
    }
}
