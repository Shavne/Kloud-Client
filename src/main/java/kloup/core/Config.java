package kloup.core;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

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

    public double value(String module, Setting s) {
        try {
            return s.clamp(Double.parseDouble(data.getProperty(module + "." + s.key(), Double.toString(s.def()))));
        } catch (NumberFormatException e) {
            return s.def();
        }
    }

    public double value(String module, String key) {
        for (Setting s : Modules.byId(module).settings()) {
            if (s.key().equals(key)) return value(module, s);
        }
        throw new IllegalArgumentException(module + "." + key);
    }

    public void cycle(String module, Setting s, int dir) {
        set(module + "." + s.key(), Double.toString(s.next(value(module, s), dir)));
    }

    /** Nicks marcados para Glow, en minúsculas. */
    public Set<String> nicks() {
        Set<String> out = new TreeSet<>();
        for (String n : data.getProperty("glow.nicks", "").split(",")) {
            if (!n.isBlank()) out.add(n);
        }
        return out;
    }

    public void setNicks(Set<String> nicks) { set("glow.nicks", String.join(",", nicks)); }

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
