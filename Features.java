package dev.squaremenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

final class Features {
    private static int eatPreviousSlot = -1;
    private static int stealDelay;

    private static boolean ready(MinecraftClient c) {
        return c.currentScreen == null && !c.player.isUsingItem()
                && c.player.getAttackCooldownProgress(0.5f) >= 1.0f;
    }

    private static void attack(MinecraftClient c, Entity target) {
        c.interactionManager.attackEntity(c.player, target);
        c.player.swingHand(Hand.MAIN_HAND);
    }

    // бьёт ближайшего враждебного моба в радиусе 4 блоков
    static void killAura(MinecraftClient c) {
        if (!ready(c)) return;
        Entity best = null;
        double bestDistance = 16;
        for (Entity e : c.world.getEntities()) {
            double d = c.player.squaredDistanceTo(e);
            if (e instanceof Monster && e.isAlive() && d <= bestDistance) {
                best = e;
                bestDistance = d;
            }
        }
        if (best != null) attack(c, best);
    }

    // пока зажата ЛКМ, бьёт цель под прицелом по готовности удара
    static void autoClicker(MinecraftClient c) {
        if (c.options.attackKey.isPressed() && ready(c)
                && c.crosshairTarget instanceof EntityHitResult hit) attack(c, hit.getEntity());
    }

    static void autoSprint(MinecraftClient c) {
        if (c.options.forwardKey.isPressed()) c.player.setSprinting(true);
    }

    static void fly(MinecraftClient c) {
        c.player.getAbilities().allowFlying = true;
        c.player.getAbilities().flying = true;
    }

    static void stopFly(MinecraftClient c) {
        if (c.player.isSpectator()) return;
        c.player.getAbilities().flying = false;
        c.player.getAbilities().allowFlying = c.player.getAbilities().creativeMode;
    }

    static void noFall(MinecraftClient c) {
        ClientPlayerEntity p = c.player;
        if (!p.isOnGround() && !p.isGliding() && (p.getAbilities().flying || p.getVelocity().y < -0.5)) {
            p.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
        }
    }

    static void fullbright(MinecraftClient c) {
        StatusEffectInstance current = c.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current == null || (!current.shouldShowIcon() && current.getDuration() < 300)) {
            c.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600, 0, false, false, false));
        }
    }

    static void stopFullbright(MinecraftClient c) {
        StatusEffectInstance current = c.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current != null && !current.shouldShowIcon()) c.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }

    static void autoEat(MinecraftClient c) {
        ClientPlayerEntity p = c.player;
        if (c.currentScreen != null) return;
        boolean hungry = p.getHungerManager().getFoodLevel() <= 14;
        if (eatPreviousSlot == -1) {
            if (!hungry) return;
            for (int i = 0; i < 9; i++) {
                if (p.getInventory().getStack(i).contains(DataComponentTypes.FOOD)) {
                    eatPreviousSlot = p.getInventory().getSelectedSlot();
                    p.getInventory().setSelectedSlot(i);
                    break;
                }
            }
        } else if (p.getHungerManager().getFoodLevel() >= 18
                || !p.getMainHandStack().contains(DataComponentTypes.FOOD)) {
            stopEat(c);
        } else {
            c.options.useKey.setPressed(true);
        }
    }

    static void stopEat(MinecraftClient c) {
        if (eatPreviousSlot == -1) return;
        c.options.useKey.setPressed(false);
        c.player.getInventory().setSelectedSlot(eatPreviousSlot);
        eatPreviousSlot = -1;
    }

    // перекладывает по одному стаку из открытого сундука каждые 3 тика
    static void chestStealer(MinecraftClient c) {
        if (!(c.currentScreen instanceof GenericContainerScreen screen) || ++stealDelay < 3) return;
        stealDelay = 0;
        var handler = screen.getScreenHandler();
        for (int i = 0; i < handler.getRows() * 9; i++) {
            if (handler.getSlot(i).hasStack()) {
                c.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, c.player);
                return;
            }
        }
    }

    // линии от прицела к живым существам, поверх интерфейса
    static void renderTracers(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!SquareMenuClient.isEnabled("Tracers") || c.player == null || c.world == null
                || c.options.hudHidden) return;
        float delta = counter.getTickProgress(false);
        Vec3d eye = c.player.getCameraPosVec(delta);
        Vec3d forward = c.player.getRotationVec(delta);
        double yaw = Math.toRadians(c.player.getYaw(delta));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d up = right.crossProduct(forward);
        float cx = ctx.getScaledWindowWidth() / 2f, cy = ctx.getScaledWindowHeight() / 2f;
        double focal = cy / Math.tan(Math.toRadians(c.options.getFov().getValue()) / 2);

        for (Entity e : c.world.getEntities()) {
            if (e == c.player || !(e instanceof LivingEntity) || !e.isAlive()) continue;
            Vec3d v = e.getLerpedPos(delta).add(0, e.getHeight() / 2, 0).subtract(eye);
            double x = v.dotProduct(right), y = -v.dotProduct(up), z = v.dotProduct(forward);
            if (z > 0.1) {
                x *= focal / z;
                y *= focal / z;
            } else {
                double n = Math.max(Math.hypot(x, y), 0.001);
                x *= cx * 2 / n;
                y *= cx * 2 / n;
            }
            int length = (int) Math.min(Math.hypot(x, y), cx * 2);
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(cx, cy);
            ctx.getMatrices().rotate((float) Math.atan2(y, x));
            ctx.fill(0, 0, length, 1, SquareMenuClient.theme.accent);
            ctx.getMatrices().popMatrix();
        }
    }
}
