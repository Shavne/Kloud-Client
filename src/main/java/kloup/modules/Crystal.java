package kloup.modules;

import static kloup.modules.Runtime.value;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Solo actúa con un cristal en la mano y un jugador enemigo cerca. */
final class Crystal {
    private static int wait;

    private Crystal() {}

    static boolean tick(Minecraft mc) {
        if (wait > 0) wait--;
        if (!Runtime.on("crystal")) return false;
        InteractionHand hand = mc.player.getOffhandItem().is(Items.END_CRYSTAL) ? InteractionHand.OFF_HAND
                : mc.player.getMainHandItem().is(Items.END_CRYSTAL) ? InteractionHand.MAIN_HAND : null;
        if (hand == null || wait > 0) return false;
        Player target = null;
        for (Player p : mc.level.players()) {
            if (p != mc.player && p.isAlive() && !p.isCreative() && !p.isSpectator() && mc.player.distanceTo(p) <= 10
                    && (target == null || mc.player.distanceTo(p) < mc.player.distanceTo(target))) target = p;
        }
        if (target == null) return false;
        boolean placeFirst = value("crystal", "order") > 0;
        boolean acted = placeFirst ? place(mc, target, hand) || attack(mc, target)
                : attack(mc, target) || place(mc, target, hand);
        if (acted) wait = (int) value("crystal", "delay");
        return acted;
    }

    private static boolean attack(Minecraft mc, Player target) {
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof EndCrystal) || !e.isAlive() || e.distanceTo(target) > 6) continue;
            if (mc.player.distanceTo(e) < value("crystal", "self")) continue;
            double reach = Math.min(value("crystal", "range"), mc.player.entityInteractionRange());
            if (Combat.distance(mc.player.getEyePosition(), e.getBoundingBox()) > reach) continue;
            mc.gameMode.attack(mc.player, e);
            mc.player.swing(InteractionHand.MAIN_HAND);
            return true;
        }
        return false;
    }

    private static boolean place(Minecraft mc, Player target, InteractionHand hand) {
        double reach = Math.min(value("crystal", "range"), mc.player.blockInteractionRange());
        BlockPos best = null;
        double bestDistance = 4;
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 0; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos p = target.blockPosition().offset(x, y, z);
                    BlockState state = mc.level.getBlockState(p);
                    if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) continue;
                    if (!mc.level.isEmptyBlock(p.above())) continue;
                    Vec3 top = new Vec3(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5);
                    if (mc.player.getEyePosition().distanceTo(top) > reach) continue;
                    if (mc.player.position().distanceTo(top) < value("crystal", "self")) continue;
                    double distance = target.position().distanceTo(top);
                    AABB space = new AABB(p.getX(), p.getY() + 1, p.getZ(), p.getX() + 1, p.getY() + 3, p.getZ() + 1);
                    if (distance < bestDistance && mc.level.getEntities(null, space).isEmpty()) {
                        best = p;
                        bestDistance = distance;
                    }
                }
            }
        }
        if (best == null) return false;
        Vec3 hit = new Vec3(best.getX() + 0.5, best.getY() + 1, best.getZ() + 0.5);
        mc.gameMode.useItemOn(mc.player, hand, new BlockHitResult(hit, Direction.UP, best, false));
        mc.player.swing(hand);
        return true;
    }
}
