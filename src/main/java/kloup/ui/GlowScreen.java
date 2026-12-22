package kloup.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import kloup.Kloup;
import kloup.core.Layout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Buscador por nick. La lista se lee en cada fotograma, así sigue entradas y salidas. */
final class GlowScreen extends Screen {
    private static final int ROWS = 6;
    private final Screen parent;
    private final StringBuilder search = new StringBuilder();

    GlowScreen(Screen parent) {
        super(Component.literal("Glow"));
        this.parent = parent;
    }

    /** Marcados primero; luego los conectados que coinciden con la búsqueda. */
    private List<String> names() {
        Set<String> marked = Kloup.config.nicks();
        String text = search.toString().toLowerCase(Locale.ROOT);
        Set<String> online = new TreeSet<>();
        if (minecraft.getConnection() != null) {
            for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
                String name = info.getProfile().name().toLowerCase(Locale.ROOT);
                if (minecraft.player == null || !name.equalsIgnoreCase(minecraft.player.getGameProfile().name())) online.add(name);
            }
        }
        List<String> out = new ArrayList<>();
        for (String n : marked) if (n.contains(text)) out.add(n);
        for (String n : online) if (n.contains(text) && !marked.contains(n)) out.add(n);
        return out.subList(0, Math.min(ROWS, out.size()));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xF00B0812, 0xF01C1030);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawCenteredString(font, "Escribe un nick y haz clic para marcarlo", width / 2, 8, Kloup.config.accent());
        g.drawCenteredString(font, "Buscar: " + search + "_", width / 2, 21, 0xFFFFFFFF);
        List<String> names = names();
        Set<String> marked = Kloup.config.nicks();
        for (int i = 0; i < names.size(); i++) {
            row(g, i, names.get(i) + (marked.contains(names.get(i)) ? "  [marcado]" : ""));
        }
        row(g, ROWS, "Quitar todos");
        row(g, ROWS + 1, "Volver");
    }

    private void row(GuiGraphics g, int i, String text) {
        int w = Layout.listWidth(width);
        g.fill((width - w) / 2, Layout.listY(i), (width + w) / 2, Layout.listY(i) + 18, 0xFF241A38);
        g.drawCenteredString(font, text, width / 2, Layout.listY(i) + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int w = Layout.listWidth(width);
        if (event.button() != 0 || event.x() < (width - w) / 2 || event.x() >= (width + w) / 2) return false;
        List<String> names = names();
        for (int i = 0; i <= ROWS + 1; i++) {
            if (event.y() < Layout.listY(i) || event.y() >= Layout.listY(i) + 18) continue;
            Set<String> marked = Kloup.config.nicks();
            if (i == ROWS) marked.clear();
            else if (i == ROWS + 1) minecraft.setScreen(parent);
            else if (i < names.size() && !marked.remove(names.get(i))) marked.add(names.get(i));
            Kloup.config.setNicks(marked);
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int c = event.codepoint();
        if (search.length() < 16 && (c == '_' || (c < 128 && Character.isLetterOrDigit(c)))) search.appendCodePoint(c);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) search.setLength(search.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
