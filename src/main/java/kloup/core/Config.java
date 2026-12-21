package kloup.core;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final int[] COLORS = {0xFF8B5CF6, 0xFFA855F7, 0xFF7C3AED, 0xFFC084FC};
    private final Path file;
    private final Properties data = new Properties();

    public Config(Path file) {
        this.file = file;
        if (Files.exists(file)) {
            try (Reader in = Files.newBufferedReader(file)) {
                data.load(in);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[KLOUP] Configuracion ilegible: " + e.getMessage());
            }
        }
    }

    public boolean on(String key) { return Boolean.parseBoolean(data.getProperty(key, "false")); }

    public void toggle(String key) { set(key, Boolean.toString(!on(key))); }

    public int accent() { return COLORS[colorIndex()]; }

    public void nextColor() { set("color", Integer.toString((colorIndex() + 1) % COLORS.length)); }

    private int colorIndex() {
        try {
            return Math.floorMod(Integer.parseInt(data.getProperty("color", "0")), COLORS.length);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void set(String key, String value) {
        data.setProperty(key, value);
        try {
            Files.createDirectories(file.getParent());
            StringWriter out = new StringWriter();
            data.store(out, "KLOUP");
            AtomicFile.write(file, out.toString());
        } catch (IOException e) {
            System.err.println("[KLOUP] No se pudo guardar: " + e.getMessage());
        }
    }
}
