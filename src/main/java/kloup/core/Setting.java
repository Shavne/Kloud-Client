package kloup.core;

/** Número (min..max) o lista de opciones; el valor siempre es un número. */
public record Setting(String key, String label, double min, double max, double step, double def, String[] options) {
    public static Setting number(String key, String label, double min, double max, double step, double def) {
        return new Setting(key, label, min, max, step, def, null);
    }

    public static Setting choice(String key, String label, int def, String... options) {
        return new Setting(key, label, 0, options.length - 1, 1, def, options);
    }

    public static Setting toggle(String key, String label, boolean def) {
        return choice(key, label, def ? 1 : 0, "NO", "SÍ");
    }

    public double clamp(double v) { return Double.isFinite(v) ? Math.max(min, Math.min(max, v)) : def; }

    /** Avanza (dir=1) o retrocede (dir=-1), dando la vuelta en los extremos. */
    public double next(double v, int dir) {
        double n = Math.round((v + dir * step) * 100) / 100.0;
        if (n > max + 1e-9) return min;
        return n < min - 1e-9 ? max : n;
    }

    public String show(double v) {
        if (options != null) return options[(int) clamp(v)];
        return v == Math.rint(v) ? Integer.toString((int) v) : Double.toString(v);
    }
}
