package com.tacticizm.adaptivetools.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** Per-player client theme for tool settings, the HUD, and every cable screen. */
public final class GuiTheme {
    private static boolean dark = true;
    private static boolean loaded;

    private GuiTheme() {}

    public static boolean dark() {
        load();
        return dark;
    }

    public static void toggle() {
        load();
        dark = !dark;
        save();
    }

    public static int text() {
        return dark() ? 0xFFE8E8E8 : 0xFF404040;
    }

    public static Identifier gui(String file) {
        String name = file.endsWith(".png") ? file.substring(0, file.length() - 4) : file;
        return Identifier.fromNamespaceAndPath("adaptivetools", "textures/gui/" + name + (dark() ? "_dark.png" : "_light.png"));
    }

    public static Identifier container(String file) {
        return gui("container/" + file);
    }

    private static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            Path path = path();
            if (path != null && Files.exists(path)) {
                dark = !"light".equals(Files.readString(path).trim());
            }
        } catch (IOException ignored) {
            dark = true;
        }
    }

    private static void save() {
        try {
            Path path = path();
            if (path != null) {
                Files.createDirectories(path.getParent());
                Files.writeString(path, dark ? "dark" : "light");
            }
        } catch (IOException ignored) {
        }
    }

    private static Path path() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.gameDirectory == null) {
            return null;
        }
        return minecraft.gameDirectory.toPath().resolve("config/adaptivetools-theme.txt");
    }
}
