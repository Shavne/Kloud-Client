package kloup;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Path;
import kloup.core.Config;
import kloup.core.PasswordStore;
import kloup.ui.Hud;
import kloup.ui.LoginScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Kloup implements ClientModInitializer {
    public static Config config;
    public static PasswordStore passwords;
    public static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("kloup");
        config = new Config(dir.resolve("kloup.properties"));
        passwords = new PasswordStore(dir.resolve("password.hash"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.kloup.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            kloup.modules.Runtime.tick(client);
            while (openKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new LoginScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("kloup", "hud"), Hud::render);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("kloup", "nametags"), kloup.ui.Nametags::render);
    }
}
