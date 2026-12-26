package dev.squaremenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static dev.squaremenu.Module.Category.*;

public class SquareMenuClient implements ClientModInitializer {
    public static Theme theme = Theme.CRIMSON;
    public static KeyBinding openKey;

    public static final List<Module> MODULES = List.of(
        new Module("KillAura", COMBAT, Features::killAura, null),
        new Module("AutoClicker", COMBAT, Features::autoClicker, null),
        new Module("Velocity", COMBAT, null, null),          // mixin
        new Module("AutoSprint", MOVEMENT, Features::autoSprint, null),
        new Module("Fly", MOVEMENT, Features::fly, Features::stopFly),
        new Module("NoFall", MOVEMENT, Features::noFall, null),
        new Module("ESP", RENDER, null, null),               // mixin
        new Module("Fullbright", RENDER, Features::fullbright, Features::stopFullbright),
        new Module("Tracers", RENDER, null, null),           // HUD
        new Module("AutoEat", MISC, Features::autoEat, Features::stopEat),
        new Module("ChestStealer", MISC, Features::chestStealer, null)
    );

    public static boolean isEnabled(String name) {
        return MODULES.stream().anyMatch(m -> m.enabled && m.name.equals(name));
    }

    @Override
    public void onInitializeClient() {
        loadTheme();
        HudElementRegistry.addLast(Identifier.of("squaremenu", "tracers"), Features::renderTracers);
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.squaremenu.open",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.create(Identifier.of("squaremenu", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            MODULES.forEach(m -> m.onTick(client));
        });
    }

    private static Path themeFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("squaremenu-theme.txt");
    }

    private static void loadTheme() {
        try {
            if (Files.exists(themeFile())) theme = Theme.valueOf(Files.readString(themeFile()).trim());
        } catch (IOException | IllegalArgumentException ignored) {
            // повреждённый файл: остаётся тема по умолчанию
        }
    }

    public static void setTheme(Theme newTheme) {
        theme = newTheme;
        try {
            Files.writeString(themeFile(), newTheme.name());
        } catch (IOException e) {
            System.err.println("Не удалось сохранить тему: " + e.getMessage());
        }
    }
}
