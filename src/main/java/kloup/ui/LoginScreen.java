package kloup.ui;

import java.util.Arrays;
import kloup.Kloup;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Crea la contraseña (dos veces) o la pide. */
public final class LoginScreen extends Screen {
    private final StringBuilder first = new StringBuilder();
    private final StringBuilder second = new StringBuilder();
    private boolean onSecond;
    private String error;

    public LoginScreen() { this(""); }

    private LoginScreen(String message) {
        super(Component.literal("KLOUP"));
        error = message;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xF00B0812, 0xF01C1030);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        boolean creating = !Kloup.passwords.exists();
        int x = width / 2 - 90;
        int y = height / 2 - 50;
        g.drawCenteredString(font, creating ? "Crea tu contraseña de KLOUP" : "Inicia sesión en KLOUP",
                width / 2, y - 18, Kloup.config.accent());
        field(g, x, y, "Contraseña", first, !onSecond);
        if (creating) field(g, x, y + 36, "Repite la contraseña", second, onSecond);
        g.drawCenteredString(font, "Enter: continuar   Tab: cambiar campo   Esc: salir",
                width / 2, y + 78, 0xFFB8AECB);
        g.drawCenteredString(font, error, width / 2, y + 94, 0xFFFF6B8A);
    }

    private void field(GuiGraphics g, int x, int y, String label, StringBuilder value, boolean active) {
        g.drawString(font, label, x, y, 0xFFE9E4F5);
        g.fill(x, y + 11, x + 180, y + 29, active ? Kloup.config.accent() : 0xFF3A2D55);
        g.fill(x + 1, y + 12, x + 179, y + 28, 0xFF120D1C);
        g.drawString(font, "*".repeat(value.codePointCount(0, value.length())), x + 5, y + 16, 0xFFFFFFFF);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        StringBuilder target = onSecond ? second : first;
        int c = event.codepoint();
        if (c >= 32 && c != 127 && target.length() < 28) target.appendCodePoint(c);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        StringBuilder target = onSecond ? second : first;
        int key = event.key();
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!target.isEmpty()) target.setLength(target.offsetByCodePoints(target.length(), -1));
            return true;
        }
        if (key == GLFW.GLFW_KEY_TAB) {
            if (!Kloup.passwords.exists()) onSecond = !onSecond;
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            submit();
            return true;
        }
        return super.keyPressed(event);
    }

    private void submit() {
        char[] a = first.toString().toCharArray();
        char[] b = second.toString().toCharArray();
        try {
            if (Kloup.passwords.exists()) {
                if (!Kloup.passwords.isReadable()) {
                    error = "Archivo dañado: borra password.hash";
                } else if (Kloup.passwords.verify(a)) {
                    first.setLength(0);
                    kloup.modules.Runtime.unlocked = true;
                    minecraft.setScreen(new MenuScreen());
                } else {
                    error = "Contraseña incorrecta";
                    first.setLength(0);
                }
            } else if (a.length < 4) {
                error = "Usa al menos 4 caracteres";
                onSecond = false;
            } else if (!onSecond) {
                onSecond = true;
                error = "";
            } else if (!Arrays.equals(a, b)) {
                error = "Las contraseñas no coinciden";
                second.setLength(0);
            } else {
                // Tras crearla se muestra el login, como pide el proyecto.
                Kloup.passwords.create(a);
                minecraft.setScreen(new LoginScreen("Contraseña creada. Inicia sesión"));
            }
        } catch (java.io.IOException | java.security.GeneralSecurityException e) {
            error = "No se pudo guardar la contraseña";
        } finally {
            Arrays.fill(a, '\0');
            Arrays.fill(b, '\0');
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
