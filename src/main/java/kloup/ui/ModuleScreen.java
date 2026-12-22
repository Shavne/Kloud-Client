package kloup.ui;

import java.util.ArrayList;
import java.util.List;
import kloup.Kloup;
import kloup.core.Layout;
import kloup.core.Modules;
import kloup.core.Setting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Ajustes de un módulo: clic izquierdo avanza, clic derecho retrocede. */
final class ModuleScreen extends Screen {
    private final Screen parent;
    private final Modules.Module module;

    ModuleScreen(Screen parent, Modules.Module module) {
        super(Component.literal(module.name()));
        this.parent = parent;
        this.module = module;
    }

    private List<String> rows() {
        List<String> rows = new ArrayList<>();
        rows.add("Activado: " + (Kloup.config.on(module.id()) ? "SÍ" : "NO"));
        for (Setting s : module.settings()) {
            rows.add(s.label() + ": " + s.show(Kloup.config.value(module.id(), s)));
        }
        if (module.id().equals("glow")) rows.add("Elegir jugadores...");
        rows.add("Volver");
        return rows;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xF00B0812, 0xF01C1030);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawCenteredString(font, module.name(), width / 2, 8, Kloup.config.accent());
        g.drawCenteredString(font, font.plainSubstrByWidth(module.description(), width - 8), width / 2, 21, 0xFFB8AECB);
        int w = Layout.listWidth(width);
        List<String> rows = rows();
        for (int i = 0; i < rows.size(); i++) {
            int y = Layout.listY(i);
            boolean over = mouseX >= (width - w) / 2 && mouseX < (width + w) / 2 && mouseY >= y && mouseY < y + 18;
            g.fill((width - w) / 2, y, (width + w) / 2, y + 18, over ? 0xFF4C3575 : 0xFF241A38);
            g.drawCenteredString(font, rows.get(i), width / 2, y + 5, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int w = Layout.listWidth(width);
        if (event.button() > 1 || event.x() < (width - w) / 2 || event.x() >= (width + w) / 2) return false;
        int count = rows().size();
        for (int i = 0; i < count; i++) {
            if (event.y() < Layout.listY(i) || event.y() >= Layout.listY(i) + 18) continue;
            if (i == 0) Kloup.config.toggle(module.id());
            else if (i == count - 1) minecraft.setScreen(parent);
            else if (i <= module.settings().size()) {
                Kloup.config.cycle(module.id(), module.settings().get(i - 1), event.button() == 0 ? 1 : -1);
            } else minecraft.setScreen(new GlowScreen(this));
            return true;
        }
        return false;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
