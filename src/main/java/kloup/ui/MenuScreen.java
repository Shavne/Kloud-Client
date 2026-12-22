package kloup.ui;

import com.mojang.blaze3d.platform.InputConstants;
import kloup.Kloup;
import kloup.core.Layout;
import kloup.core.Modules;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Menú "Núcleo": categorías en anillo y panel a la derecha. */
public final class MenuScreen extends Screen {
    private static final String[] CATEGORIES = {"COMBAT", "PLAYER", "RENDER", "MISC", "SETTINGS"};
    private int selected;
    private boolean binding;

    public MenuScreen() { super(Component.literal("KLOUP")); }

    private String[] rows() {
        if (CATEGORIES[selected].equals("SETTINGS")) return new String[] {
            "Tecla: " + (binding ? "..." : Kloup.openKey.getTranslatedKeyMessage().getString()),
            "Tono morado"};
        return Modules.in(CATEGORIES[selected]).stream()
                .map(m -> m.name() + (Kloup.config.on(m.id()) ? ": ON" : ": OFF"))
                .toArray(String[]::new);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xE00B0812, 0xE01C1030);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int accent = Kloup.config.accent();
        g.drawCenteredString(font, "KLOUP", Layout.ringCenter(width), height / 2 - 4, accent);
        for (int i = 0; i < CATEGORIES.length; i++) {
            button(g, Layout.ringX(width, i), Layout.ringY(height, i), Layout.RING_WIDTH, CATEGORIES[i], i == selected, mouseX, mouseY);
        }
        String[] rows = rows();
        g.drawString(font, CATEGORIES[selected], Layout.panelX(width), Layout.titleY(height), accent);
        for (int i = 0; i < rows.length; i++) {
            button(g, Layout.panelX(width), Layout.rowY(height, i), Layout.panelWidth(width), rows[i], false, mouseX, mouseY);
        }
        if (!CATEGORIES[selected].equals("SETTINGS")) {
            g.drawCenteredString(font, "Clic: ON/OFF   Clic derecho: ajustes", width / 2, height - 14, 0xFFB8AECB);
        }
    }

    private void button(GuiGraphics g, int x, int y, int w, String text, boolean active, int mx, int my) {
        int color = active ? Kloup.config.accent() : inside(mx, my, x, y, w) ? 0xFF4C3575 : 0xFF241A38;
        g.fill(x, y, x + w, y + Layout.BUTTON_HEIGHT, color);
        // Recorta nombres de tecla largos para que no salgan del botón.
        g.drawCenteredString(font, font.plainSubstrByWidth(text, w - 4), x + w / 2, y + 5, 0xFFFFFFFF);
    }

    private static boolean inside(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + Layout.BUTTON_HEIGHT;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean right = event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
        if (!right && event.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (inside(event.x(), event.y(), Layout.ringX(width, i), Layout.ringY(height, i), Layout.RING_WIDTH)) {
                selected = i;
                binding = false;
                return true;
            }
        }
        binding = false; // Un clic cancela la espera de tecla.
        for (int i = 0; i < rows().length; i++) {
            if (inside(event.x(), event.y(), Layout.panelX(width), Layout.rowY(height, i), Layout.panelWidth(width))) {
                if (CATEGORIES[selected].equals("SETTINGS")) {
                    if (i == 0) binding = true;
                    else Kloup.config.nextColor();
                } else {
                    Modules.Module module = Modules.in(CATEGORIES[selected]).get(i);
                    if (right) minecraft.setScreen(new ModuleScreen(this, module));
                    else Kloup.config.toggle(module.id());
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding) {
            if (!event.isEscape()) {
                Kloup.openKey.setKey(InputConstants.getKey(event));
                KeyMapping.resetMapping();
                minecraft.options.save();
            }
            binding = false;
            return true;
        }
        if (Kloup.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
