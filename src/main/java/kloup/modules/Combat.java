package kloup.modules;

import static kloup.modules.Runtime.value;

import kloup.core.Maths;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Combat {
    private static int wait;

    private Combat() {}

    static void killAura(Minecraft mc) {
        if (wait > 0) wait--;
        double range = Math.min(value("killaura", "range"), mc.player.entityInteractionRange());
        LivingEntity target = find(mc, "killaura", range);
        if (target == null) return;
        int rotation = (int) value("killaura", "rotation");
        if (rotation > 0) {
            float[] want = angles(mc, target, (int) value("killaura", "part"));
            turn(mc, want, rotation == 1 ? 30 : 180);
            if (Math.abs(Maths.wrap(want[0] - mc.player.getYRot())) > 15) return;
        }
        if (wait > 0 || mc.player.getAttackStrengthScale(0.5f) < 1) return;
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
        wait = (int) value("killaura", "delay");
    }

    static void aimbot(Minecraft mc) {
        LivingEntity target = find(mc, "aimbot", value("aimbot", "range"));
        if (target == null) return;
        turn(mc, angles(mc, target, (int) value("aimbot", "part")), (float) value("aimbot", "speed"));
    }

    private static void turn(Minecraft mc, float[] want, float step) {
        mc.player.setYRot(Maths.approach(mc.player.getYRot(), want[0], step));
        mc.player.setXRot(Maths.approach(mc.player.getXRot(), want[1], step));
    }

    private static float[] angles(Minecraft mc, LivingEntity e, int part) {
        Vec3 point = part == 0 ? e.getEyePosition()
                : part == 1 ? e.getBoundingBox().getCenter() : new Vec3(e.getX(), e.getY() + 0.2, e.getZ());
        Vec3 d = point.subtract(mc.player.getEyePosition());
        return Maths.look(d.x, d.y, d.z);
    }

    private static LivingEntity find(Minecraft mc, String module, double range) {
        int priority = (int) value(module, "priority");
        Vec3 eye = mc.player.getEyePosition();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity e) || !valid(mc, module, e)) continue;
            double distance = distance(eye, e.getBoundingBox());
            if (distance > range || !mc.player.hasLineOfSight(e)) continue;
            double score = distance;
            if (priority == 1) score = e.getHealth() + e.getAbsorptionAmount();
            if (priority == 2) score = Math.abs(Maths.wrap(angles(mc, e, 1)[0] - mc.player.getYRot()));
            if (score < bestScore) {
                best = e;
                bestScore = score;
            }
        }
        return best;
    }

    private static boolean valid(Minecraft mc, String module, LivingEntity e) {
        if (e == mc.player || !e.isAlive() || e instanceof ArmorStand) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && value(module, "players") > 0;
        if (e instanceof Enemy) return value(module, "mobs") > 0;
        return e instanceof Mob && value(module, "animals") > 0;
    }

    static double distance(Vec3 from, AABB box) {
        double x = Math.max(box.minX, Math.min(from.x, box.maxX));
        double y = Math.max(box.minY, Math.min(from.y, box.maxY));
        double z = Math.max(box.minZ, Math.min(from.z, box.maxZ));
        return from.distanceTo(new Vec3(x, y, z));
    }
}
