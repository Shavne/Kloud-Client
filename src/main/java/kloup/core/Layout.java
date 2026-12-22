package kloup.core;

/** Geometría del menú, usada tanto al dibujar como en las pruebas. */
public final class Layout {
    public static final int RING_WIDTH = 70;
    public static final int BUTTON_HEIGHT = 18;
    private static final int RADIUS = 70;

    private Layout() {}

    public static int ringCenter(int width) { return Math.max(104, (int) (width * 0.28)); }

    public static int ringX(int width, int i) {
        return (int) (ringCenter(width) + RADIUS * Math.sin(i * Math.PI / 3)) - RING_WIDTH / 2;
    }

    public static int ringY(int height, int i) {
        return (int) (height / 2 - RADIUS * Math.cos(i * Math.PI / 3)) - BUTTON_HEIGHT / 2;
    }

    public static int panelX(int width) { return Math.max(ringCenter(width) + 104, (int) (width * 0.55)); }

    public static int panelWidth(int width) { return Math.min(180, width - panelX(width) - 8); }

    public static int titleY(int height) { return height / 2 - 50; }

    public static int rowY(int height, int i) { return height / 2 - 34 + i * 22; }

    /** Pantalla de ajustes de un módulo y lista de Glow. */
    public static int listWidth(int width) { return Math.min(300, width - 20); }

    public static int listY(int i) { return 34 + i * 19; }
}
