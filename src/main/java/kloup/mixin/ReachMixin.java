package kloup.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import kloup.modules.Runtime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class ReachMixin {
    @ModifyReturnValue(method = "entityInteractionRange()D", at = @At("RETURN"))
    private double kloup$entity(double original) {
        return (Object) this == Minecraft.getInstance().player && Runtime.on("reach")
                ? Math.max(original, Runtime.value("reach", "entity")) : original;
    }

    @ModifyReturnValue(method = "blockInteractionRange()D", at = @At("RETURN"))
    private double kloup$block(double original) {
        return (Object) this == Minecraft.getInstance().player && Runtime.on("reach")
                ? Math.max(original, Runtime.value("reach", "block")) : original;
    }
}
