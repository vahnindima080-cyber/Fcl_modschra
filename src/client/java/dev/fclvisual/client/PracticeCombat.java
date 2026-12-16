package dev.fclvisual.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Practice combat modules, intentionally restricted to integrated singleplayer worlds. */
public final class PracticeCombat {
    private static boolean killAuraEnabled;
    private static boolean aimEnabled;
    private static boolean triggerBotEnabled;
    private static double range = 4.0;
    private static int aps = 8;
    private static int ticksUntilAttack;

    private PracticeCombat() {}

    public static boolean isKillAuraEnabled() { return killAuraEnabled; }
    public static boolean isAimEnabled() { return aimEnabled; }
    public static boolean isTriggerBotEnabled() { return triggerBotEnabled; }
    public static double getRange() { return range; }
    public static int getAps() { return aps; }

    public static void setKillAuraEnabled(boolean value) { killAuraEnabled = value; }
    public static void setAimEnabled(boolean value) { aimEnabled = value; }
    public static void setTriggerBotEnabled(boolean value) { triggerBotEnabled = value; }
    public static void adjustRange(double delta) { range = Math.max(1.0, Math.min(6.0, range + delta)); }
    public static void adjustAps(int delta) { aps = Math.max(1, Math.min(20, aps + delta)); }

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null || client.gameMode == null) return;
        if (client.getSingleplayerServer() == null) {
            ticksUntilAttack = 0;
            return;
        }
        if (!killAuraEnabled && !aimEnabled && !triggerBotEnabled) return;

        LivingEntity target = null;
        if (killAuraEnabled || aimEnabled) {
            target = client.level.getEntitiesOfClass(
                    LivingEntity.class,
                    client.player.getBoundingBox().inflate(range),
                    entity -> entity != client.player && entity.isAlive()
                            && !entity.isSpectator() && client.player.distanceTo(entity) <= range
            ).stream().min(Comparator.comparingDouble(client.player::distanceTo)).orElse(null);
            if (target != null) rotateToward(client, target);
        } else if (triggerBotEnabled && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != client.player && living.isAlive()
                && client.player.distanceTo(living) <= range) {
            target = living;
        }

        if (!killAuraEnabled && !triggerBotEnabled) return;
        if (ticksUntilAttack > 0) {
            ticksUntilAttack--;
            return;
        }
        if (target != null && client.player.getAttackStrengthScale(0.5F) >= 1.0F) {
            client.gameMode.attack(client.player, target);
            client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            ticksUntilAttack = Math.max(1, 20 / aps);
        }
    }

    private static void rotateToward(Minecraft client, LivingEntity target) {
        Vec3 eye = client.player.getEyePosition();
        Vec3 aim = target.position().add(0.0, target.getBbHeight() * 0.65, 0.0);
        Vec3 delta = aim.subtract(eye);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        client.player.setYRot(yaw);
        client.player.setYHeadRot(yaw);
        client.player.setXRot(pitch);
    }
}
