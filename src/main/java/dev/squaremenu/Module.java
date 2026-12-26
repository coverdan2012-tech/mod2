package dev.squaremenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import java.util.function.Consumer;

public class Module {
    public enum Category { COMBAT, MOVEMENT, RENDER, MISC }

    public final String name;
    public final Category category;
    private final Consumer<MinecraftClient> tick, disable;
    public boolean enabled;

    public Module(String name, Category category, Consumer<MinecraftClient> tick, Consumer<MinecraftClient> disable) {
        this.name = name;
        this.category = category;
        this.tick = tick;
        this.disable = disable;
    }

    public void toggle(MinecraftClient client) {
        enabled = !enabled;
        if (client.player == null) return;
        if (!enabled && disable != null) disable.accept(client);
        client.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.6f, enabled ? 1.6f : 0.8f);
    }

    public void onTick(MinecraftClient client) {
        if (enabled && tick != null && client.player != null && client.world != null
                && client.interactionManager != null) tick.accept(client);
    }
}
