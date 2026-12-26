package dev.squaremenu.mixin;

import dev.squaremenu.SquareMenuClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class EspMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void squaremenu$esp(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof LivingEntity && entity != MinecraftClient.getInstance().player
                && SquareMenuClient.isEnabled("ESP")) cir.setReturnValue(true);
    }
}
