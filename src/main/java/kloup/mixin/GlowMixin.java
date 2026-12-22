package kloup.mixin;

import java.util.Locale;
import kloup.Kloup;
import kloup.modules.Runtime;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class GlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void kloup$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Runtime.on("glow") && entity instanceof Player p
                && Kloup.config.nicks().contains(p.getGameProfile().name().toLowerCase(Locale.ROOT))) {
            cir.setReturnValue(true);
        }
    }
}
