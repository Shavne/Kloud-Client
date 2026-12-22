package kloup.mixin;

import kloup.modules.Runtime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class MotionMixin {
    @ModifyVariable(method = "lerpMotion(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), argsOnly = true)
    private Vec3 kloup$knockback(Vec3 original) {
        return (Object) this == Minecraft.getInstance().player && Runtime.on("antikb")
                ? Knockback.scale(original) : original;
    }
}
