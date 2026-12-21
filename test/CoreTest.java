import java.awt.Rectangle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import kloup.core.Config;
import kloup.core.Layout;
import kloup.core.PasswordStore;

public class CoreTest {
    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    private static void checkLayout(int w, int h) {
        List<Rectangle> boxes = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            boxes.add(new Rectangle(Layout.ringX(w, i), Layout.ringY(h, i), Layout.RING_WIDTH, Layout.BUTTON_HEIGHT));
        }
        for (int i = 0; i < 2; i++) {
            boxes.add(new Rectangle(Layout.panelX(w), Layout.rowY(h, i), Layout.panelWidth(w), Layout.BUTTON_HEIGHT));
        }
        Rectangle screen = new Rectangle(0, 0, w, h);
        for (int i = 0; i < boxes.size(); i++) {
            check(screen.contains(boxes.get(i)), "botón " + i + " fuera en " + w + "x" + h);
            for (int j = i + 1; j < boxes.size(); j++) {
                check(!boxes.get(i).intersects(boxes.get(j)), "botones " + i + "/" + j + " solapados en " + w + "x" + h);
            }
        }
        check(Layout.panelWidth(w) >= 100, "panel estrecho en " + w);
        check(Layout.titleY(h) + 9 < Layout.rowY(h, 0), "título sobre un botón");
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("kloup");
        Path hash = dir.resolve("kloup/password.hash");
        PasswordStore store = new PasswordStore(hash);
        check(!store.exists(), "no debe existir al inicio");
        store.create("morado-ñ1".toCharArray());
        PasswordStore again = new PasswordStore(hash);
        check(again.exists() && again.verify("morado-ñ1".toCharArray()), "debe persistir");
        check(!again.verify("otra".toCharArray()), "debe rechazar otra");
        check(!Files.readString(hash).contains("morado"), "sin texto plano");
        check(Files.readString(hash).startsWith("600000:"), "iteraciones guardadas");
        Files.writeString(hash, "dañado");
        check(!again.isReadable(), "debe detectar el daño");
        check(!again.verify("morado-ñ1".toCharArray()), "archivo dañado no da acceso");

        Path file = dir.resolve("kloup/kloup.properties");
        Config config = new Config(file);
        config.toggle("hud");
        config.nextColor();
        Config loaded = new Config(file);
        check(loaded.on("hud") && loaded.accent() == Config.COLORS[1], "ajustes persistentes");
        Files.writeString(file, "color=abc\n");
        check(new Config(file).accent() == Config.COLORS[0], "color dañado usa el primero");

        // Todas las escalas de GUI de las resoluciones pedidas (mínimo 320x240).
        int[][] windows = {{320, 240}, {640, 480}, {1280, 720}, {1920, 1080}};
        for (int[] win : windows) {
            for (int scale = 1; scale == 1 || (win[0] / scale >= 320 && win[1] / scale >= 240); scale++) {
                checkLayout((win[0] + scale - 1) / scale, (win[1] + scale - 1) / scale);
            }
        }
        for (int w = 320; w <= 3840; w++) checkLayout(w, 240);

        System.out.println("Todas las pruebas pasaron");
    }
}
