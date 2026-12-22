package kloup.core;

import static kloup.core.Setting.*;

import java.util.List;

public final class Modules {
    public record Module(String id, String name, String category, String description, List<Setting> settings) {}

    public static final List<Module> ALL = List.of(
        new Module("killaura", "Kill Aura", "COMBAT", "Ataca solo al objetivo cercano", List.of(
            number("range", "Rango", 2, 6, 0.5, 3), number("delay", "Pausa extra (ticks)", 0, 20, 1, 0),
            choice("rotation", "Giro", 1, "Ninguno", "Suave", "Instantáneo"),
            choice("part", "Apuntar a", 1, "Cabeza", "Pecho", "Pies"),
            choice("priority", "Prioridad", 0, "Distancia", "Vida", "Ángulo"),
            toggle("players", "Jugadores", true), toggle("mobs", "Monstruos", true),
            toggle("animals", "Otras criaturas", false))),
        new Module("reach", "Reach", "COMBAT", "Más alcance (el servidor puede negarlo)", List.of(
            number("entity", "Entidades", 3, 6, 0.25, 3.5), number("block", "Bloques", 4.5, 6, 0.25, 4.5))),
        new Module("crystal", "Auto Crystal", "COMBAT", "Pone y rompe cristales. Lleva uno en mano", List.of(
            number("range", "Rango", 3, 6, 0.5, 4.5), number("self", "Distancia mínima a ti", 0, 6, 0.5, 4),
            number("delay", "Pausa (ticks)", 1, 20, 1, 4),
            choice("order", "Primero", 0, "Romper", "Colocar"))),
        new Module("aimbot", "Aimbot", "COMBAT", "Gira la cámara hacia el objetivo", List.of(
            number("range", "Rango", 3, 12, 0.5, 5), number("speed", "Grados por tick", 2, 40, 2, 10),
            choice("part", "Apuntar a", 1, "Cabeza", "Pecho", "Pies"),
            choice("priority", "Prioridad", 2, "Distancia", "Vida", "Ángulo"),
            toggle("players", "Jugadores", true), toggle("mobs", "Monstruos", true),
            toggle("animals", "Otras criaturas", false))),
        new Module("antikb", "Anti-KB", "COMBAT", "Reduce el retroceso recibido", List.of(
            number("horizontal", "Horizontal %", 0, 100, 10, 0), number("vertical", "Vertical %", 0, 100, 10, 0))),
        new Module("totem", "Auto Totem", "PLAYER", "Pone un tótem en la mano secundaria", List.of(
            number("health", "Con vida igual o menor", 2, 20, 1, 20))),
        new Module("armor", "Auto Armadura", "PLAYER", "Equipa la mejor armadura que tengas", List.of(
            number("delay", "Pausa (ticks)", 2, 20, 1, 5))),
        new Module("glow", "Glow", "RENDER", "Resalta a los jugadores que marques", List.of()),
        new Module("freecam", "Freecam", "RENDER", "Mueve la cámara sin mover tu personaje", List.of(
            number("speed", "Velocidad", 0.2, 2, 0.2, 0.6))),
        new Module("nametag", "Nametag", "RENDER", "Nick, armadura y durabilidad", List.of(
            number("range", "Distancia máxima", 16, 128, 16, 64))),
        new Module("hud", "HUD de info", "MISC", "FPS, ping y coordenadas (fase 1)", List.of()));

    private Modules() {}

    public static List<Module> in(String category) {
        return ALL.stream().filter(m -> m.category().equals(category)).toList();
    }

    public static Module byId(String id) {
        return ALL.stream().filter(m -> m.id().equals(id)).findFirst().orElseThrow();
    }
}
