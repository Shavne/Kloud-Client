# KLOUP 0.2.0 para Minecraft 1.21.11 (Fabric)

**Sin probar dentro de Minecraft.** Úsalo en tu mundo o en un servidor que lo permita. No evade anticheats.

## Módulos
- Combat: Kill Aura, Reach, Auto Crystal, Aimbot, Anti-KB
- Player: Auto Totem, Auto Armadura
- Render: Glow, Freecam, Nametag
- Misc: HUD de info (de la fase 1)

Clic: activar. Clic derecho: ajustes. Funcionan tras iniciar sesión en cada arranque del juego.

## Límites conocidos
- Reach: el servidor decide; más allá de su margen ignora el golpe.
- Auto Crystal: no calcula daño. La distancia mínima es la única protección. Necesita obsidiana o bedrock.
- Kill Aura tiene prioridad sobre Aimbot. Con Freecam activo se pausa el combate.
- Glow usa el color de equipo (blanco sin equipo).
- Auto Armadura no valora encantamientos.

## Instalar
Fabric Loader 0.20.1+, Fabric API 0.141.7+1.21.11 y el JAR de KLOUP en `mods`. Tecla K.
Compilar: subir todo a GitHub; Actions usa Java 25 y Gradle 9.9.4.

## Pruebas en Minecraft
Activa un módulo cada vez, en un mundo creativo para preparar y en supervivencia para probar.
Prueba después Freecam (muerte, cambio de dimensión, apagarlo) y el reinicio del juego.
Contraseña olvidada: borra `.minecraft/config/kloup/password.hash`.
