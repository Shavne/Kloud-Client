package kloup.ui;

import kloup.Kloup;
import kloup.core.Maths;
import kloup.modules.Runtime;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Nametags {
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Nametags() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!Runtime.on("nametag") || mc.level == null || mc.player == null || mc.options.hideGui) return;
        Camera camera = mc.gameRenderer.getMainCamera();
        double range = Runtime.value("nametag", "range");
        float partial = delta.getGameTimeDeltaPartialTick(true);
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator() || mc.player.distanceTo(p) > range) continue;
            Vec3 d = p.getPosition(partial).add(0, p.getBbHeight() + 0.8, 0).subtract(camera.position());
            float[] at = Maths.project(d.x, d.y, d.z, camera.yRot(), camera.xRot(),
                    mc.options.fov().get(), g.guiWidth(), g.guiHeight());
            if (at == null) continue;
            int x = (int) at[0];
            int y = (int) at[1];
            g.drawCenteredString(mc.font, p.getGameProfile().name(), x, y - 28, Kloup.config.accent());
            int column = x - 48;
            for (EquipmentSlot slot : SLOTS) {
                ItemStack stack = p.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.renderItem(stack, column + 4, y - 18);
                    int left = Maths.durability(stack.getDamageValue(), stack.getMaxDamage());
                    g.drawCenteredString(mc.font, left + "%", column + 12, y, left > 25 ? 0xFFFFFFFF : 0xFFFF6B8A);
                }
                column += 24;
            }
        }
    }
}
