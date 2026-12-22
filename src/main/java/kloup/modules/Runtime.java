package kloup.modules;

import kloup.Kloup;
import net.minecraft.client.Minecraft;

/** Orden fijo de los módulos, para que no se pisen entre sí. */
public final class Runtime {
    /** Los módulos solo funcionan después de iniciar sesión en esta partida del juego. */
    public static boolean unlocked;

    private Runtime() {}

    public static boolean on(String id) { return unlocked && Kloup.config.on(id); }

    public static double value(String id, String key) { return Kloup.config.value(id, key); }

    public static void tick(Minecraft mc) {
        Freecam.tick(mc);
        if (mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null
                || !mc.player.isAlive() || mc.player.isSpectator()) return;
        if (!Inventory.totem(mc)) Inventory.armor(mc);
        if (Freecam.active) return;
        if (Crystal.tick(mc)) return;
        if (on("killaura")) Combat.killAura(mc);
        else if (on("aimbot")) Combat.aimbot(mc);
    }
}
