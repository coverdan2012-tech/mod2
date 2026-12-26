package dev.squaremenu.mixin;

import dev.squaremenu.SquareMenuClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class VelocityMixin {
    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void squaremenu$noKnockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        if (player != null && packet.getEntityId() == player.getId() && SquareMenuClient.isEnabled("Velocity")) {
            Vec3d v = player.getVelocity();
            player.setVelocity(0, v.y, 0);
        }
    }
}
