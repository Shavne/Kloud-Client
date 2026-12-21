package kloup.ui;

import kloup.Kloup;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class Hud {
    private Hud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!Kloup.config.on("hud") || mc.player == null || mc.options.hideGui) return;
        PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
        String top = "KLOUP  FPS " + mc.getFps() + "  Ping " + (info == null ? 0 : info.getLatency()) + " ms";
        String pos = String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        g.drawString(mc.font, top, 4, 4, Kloup.config.accent());
        g.drawString(mc.font, pos, 4, 15, 0xFFFFFFFF);
    }
}
