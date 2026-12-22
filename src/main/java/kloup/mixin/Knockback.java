package kloup.mixin;

import kloup.modules.Runtime;
import net.minecraft.world.phys.Vec3;

final class Knockback {
    private Knockback() {}

    static Vec3 scale(Vec3 v) {
        double h = Runtime.value("antikb", "horizontal") / 100;
        return new Vec3(v.x * h, v.y * Runtime.value("antikb", "vertical") / 100, v.z * h);
    }
}
