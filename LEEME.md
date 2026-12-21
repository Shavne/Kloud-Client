# KLOUP 0.1.2 (fase 1) para Minecraft 1.21.11

## Estado
Incluye contraseña, menú en anillo, cambio de tecla y tono, y HUD de FPS, ping y coordenadas.
Faltan visuales, movimiento, jugador, combate, perfiles y otras versiones.
Aún no se ha probado dentro de Minecraft.

## Versiones
Minecraft 1.21.11 · Fabric Loader 0.20.1 · Fabric API 0.141.7+1.21.11 · Loom 1.20.2
Para compilar (lo hace GitHub): Java 25 y Gradle 9.9.4. El mod genera código Java 21.

## Compilar en GitHub
Sube todo el contenido de esta carpeta, incluidos `.github`, `src` y `test`.
En Actions, abre la ejecución y descarga el artefacto KLOUP-1.21.11.

## Instalar
1. Instala Fabric Loader 0.20.1 o posterior para 1.21.11 (fabricmc.net).
2. Copia en la carpeta `mods` el JAR de KLOUP y Fabric API 0.141.7+1.21.11.
3. Abre el perfil Fabric, entra en un mundo y pulsa K.

## Archivos del mod
En `.minecraft/config/kloup/`: `password.hash` y `kloup.properties`.
Contraseña olvidada: borra `password.hash`.
Es un bloqueo del menú, no protege contra quien tenga acceso a tus archivos.

## Cambio de tecla
SETTINGS > Tecla, y pulsa la nueva (Esc cancela). Solo teclado. Se guarda en `.minecraft/options.txt`.

## Lista de prueba en Minecraft
1. K, crear contraseña, probar una incorrecta y la correcta.
2. Activar HUD, cambiar tono y tecla.
3. Cerrar el juego del todo, abrirlo y comprobar que todo se conserva.
4. Probar el menú con distintos tamaños de ventana y escalas de interfaz.
