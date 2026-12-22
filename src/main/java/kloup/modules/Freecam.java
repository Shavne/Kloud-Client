package kloup.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class Freecam {
    public static boolean active;
    public static float yaw;
    public static float pitch;
    private static LocalPlayer owner;
    private static Vec3 previous;
    private static Vec3 position;

    private Freecam() {}

    static void tick(Minecraft mc) {
        if (active && mc.player != owner) active = false; // murió o cambió de mundo
        boolean want = Runtime.on("freecam") && mc.player != null && mc.player.isAlive();
        if (want && !active) {
            owner = mc.player;
            position = previous = owner.getEyePosition();
            yaw = owner.getYRot();
            pitch = owner.getXRot();
            owner.input = new ClientInput(); // entrada vacía: el personaje se queda quieto
            active = true;
        } else if (!want && active) {
            owner.input = new KeyboardInput(mc.options);
            active = false;
        }
        if (!active) return;
        previous = position;
        if (mc.screen != null) return;
        double forward = axis(mc.options.keyUp.isDown(), mc.options.keyDown.isDown());
        double side = axis(mc.options.keyLeft.isDown(), mc.options.keyRight.isDown());
        double up = axis(mc.options.keyJump.isDown(), mc.options.keyShift.isDown());
        double speed = Runtime.value("freecam", "speed");
        double sin = Math.sin(Math.toRadians(yaw)), cos = Math.cos(Math.toRadians(yaw));
        position = position.add((-sin * forward + cos * side) * speed, up * speed, (cos * forward + sin * side) * speed);
    }

    private static int axis(boolean plus, boolean minus) { return (plus ? 1 : 0) - (minus ? 1 : 0); }

    public static Vec3 position(float partial) { return previous.lerp(position, partial); }

    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90, Math.min(90, pitch + (float) dy * 0.15f));
    }
}
