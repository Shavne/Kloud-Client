package kloup.core;

/** Cálculos sin Minecraft, cubiertos por las pruebas. */
public final class Maths {
    private Maths() {}

    public static float wrap(float degrees) {
        float d = degrees % 360;
        if (d >= 180) d -= 360;
        return d < -180 ? d + 360 : d;
    }

    /** {yaw, pitch} de Minecraft para mirar en la dirección dada. */
    public static float[] look(double dx, double dy, double dz) {
        return new float[] {wrap((float) Math.toDegrees(Math.atan2(dz, dx)) - 90),
                (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)))};
    }

    public static float approach(float current, float target, float maxStep) {
        return current + Math.max(-maxStep, Math.min(maxStep, wrap(target - current)));
    }

    /** Punto en pantalla de un desplazamiento desde la cámara, o null si queda detrás. */
    public static float[] project(double dx, double dy, double dz, float yaw, float pitch, double fov, int w, int h) {
        double sy = Math.sin(Math.toRadians(yaw)), cy = Math.cos(Math.toRadians(yaw));
        double sp = Math.sin(Math.toRadians(pitch)), cp = Math.cos(Math.toRadians(pitch));
        double forward = -sy * cp * dx - sp * dy + cy * cp * dz;
        if (forward < 0.1) return null;
        double right = -cy * dx - sy * dz;
        double up = -sy * sp * dx + cp * dy + cy * sp * dz;
        double focal = h / 2.0 / Math.tan(Math.toRadians(fov) / 2);
        return new float[] {(float) (w / 2.0 + right / forward * focal), (float) (h / 2.0 - up / forward * focal)};
    }

    public static int durability(int damage, int max) {
        return max <= 0 ? 100 : Math.max(0, Math.min(100, (max - damage) * 100 / max));
    }
}
