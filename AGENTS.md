# AGENTS.md — Memoria del proyecto "Bajo la Aguja"

> Lee este archivo antes de trabajar. Actualízalo después de CADA tarea.
> No guardes claves ni contraseñas aquí ni en el repo.

## Visión
Mod para Minecraft Java 1.21.1 (Fabric Loader + Fabric API, Java 21) llamado **Bajo la Aguja** (`bajolaaguja`).
Fantasía: el jugador despierta una máquina de investigación colosal con una aguja que perfora el mundo. La máquina escucha, escanea y aprende. Cada hallazgo la hace crecer y revela que bajo la tierra hay algo que no debía despertarse. Tono: asombro, misterio, tensión.

## Estado actual (fase)
- **Fase 1 (Proyecto base) — EN CURSO / base compilable lograda.**
- Fases siguientes NO iniciadas: máquina funcional completa, investigación/progresión, mundo/criaturas/transformación, arte/sonido/jefes/final, pruebas/rendimiento.

## Qué hay hecho
- Proyecto Fabric 1.21.1 configurado y **compila** (`./gradlew build` exitoso).
- Mod id: `bajolaaguja`, paquete Java: `com.bajolaaguja`.
- Entrypoints: `com.bajolaaguja.BajoLaAguja` (main), `com.bajolaaguja.client.BajoLaAgujaClient` (client).
- Contenido mínimo registrado (Fase 1, placeholder funcional para validar pipeline):
  - Bloque `nucleo_aguja` (Núcleo de la Aguja) — bloque sólido, metal/cobre, drop con herramienta.
  - Bloque `bloque_maquina` (Bloque de Máquina) — casing base.
  - Item `fragmento_desconocido` (Fragmento Desconocido) — item de lore/material futuro.
  - Pestaña creativa propia: "Bajo la Aguja" / "Beneath the Needle".
- Recursos:
  - Blockstates + modelos de bloque/item para los 2 bloques.
  - Modelo de item generado para `fragmento_desconocido`.
  - Texturas 16x16 originales (generadas por script Python, paleta propia: bronce/cobre + acero + cristal cian) para los 2 bloques y el fragmento.
  - Icono del mod 64x64 original (`assets/bajolaaguja/icon.png`).
  - Idiomas: `es_es.json` (principal) y `en_us.json`.
- Mixins: configuración vacía creada (`bajolaaguja.mixins.json` y `bajolaaguja.client.mixins.json`) para futuro uso.
- `build.gradle` adaptado al nombre del mod; `gradle.properties` apunta a MC 1.21.1, loader 0.20.1, Fabric API 0.116.19+1.21.1, Loom 1.20-SNAPSHOT.

## Estructura clave
- `src/main/java/com/bajolaaguja/BajoLaAguja.java` — inicializador común.
- `src/main/java/com/bajolaaguja/registry/ModBlocks.java` — registro de bloques.
- `src/main/java/com/bajolaaguja/registry/ModItems.java` — registro de items + pestaña creativa.
- `src/client/java/com/bajolaaguja/client/BajoLaAgujaClient.java` — inicializador cliente.
- `src/main/resources/fabric.mod.json` — metadatos del mod.
- `src/main/resources/assets/bajolaaguja/` — assets (lang, models, blockstates, textures).
- `src/main/resources/data/bajolaaguja/` — datapack (recetas/loot/advancements) — carpetas creadas, contenido pendiente.

## Decisiones y por qué
- **Fabric + Mojang mappings oficiales**: pedido explícito (1.21.1, Fabric). Mojang mappings simplifican nombres.
- **Java 21 target**: requerido por el enunciado. Nota: Loom 1.20.x exige ejecutar Gradle con JDK 25+; el `sourceCompatibility/targetCompatibility` y `release` siguen en 21.
- **Arquitectura por registros separados** (`ModBlocks`, `ModItems`): escalable para cuando se añadan block entities, menús, sonidos, etc.
- **Pestaña creativa propia**: buena UX desde el minuto 1 y facilita pruebas en creativo.
- **Texturas placeholder originales** (no copiadas): cumplen "nada copiado" y permiten compilar/probar; se reemplazarán por arte final en Fase 5.
- **Sin GeckoLib todavía**: se añadirá en Fase 2/5 cuando exista la entidad/bloque animado de la máquina; evita dependencia innecesaria hasta entonces.
- **Nombre/tono en español**: coherente con la fantasía ("Bajo la Aguja").

## Cómo compilar / probar
Requisitos: JDK 21+ para ejecutar (Loom 1.20.x requiere JDK 25 para correr Gradle; el bytecode objetivo es Java 21). En este entorno se usó Temurin JDK 25 en `/tmp/opencode/jdk-25.0.13.1+2` (descargado en `/tmp`, no en el repo).

```bash
export JAVA_HOME=/ruta/a/jdk-25
export PATH=$JAVA_HOME/bin:$PATH
./gradlew build
```
Artefacto: `build/libs/bajolaaguja-0.1.0.jar`.

**Prueba en juego (manual, no realizada en este entorno headless):**
1. Instalar Fabric Loader 0.20.1+ para MC 1.21.1 y Fabric API.
2. Copiar el jar a `mods/`.
3. En creativo, abrir la pestaña "Bajo la Aguja": deben aparecer Núcleo de la Aguja, Bloque de Máquina y Fragmento Desconocido.
4. Colocar los bloques: deben renderizar con textura propia y soltar el ítem correspondiente (loot table pendiente de definir explícitamente; por defecto block drop puede necesitar ajuste).

## Errores / problemas conocidos
- **No se ha ejecutado el juego** (entorno sin GUI/headless). La compilación Java pasa; falta prueba en cliente/servidor real.
- **Loot tables no definidas**: los bloques pueden no dropear nada sin loot table explícita en 1.21 (data-driven). PENDIENTE.
- **Recetas/avances/guía**: no creados aún.
- **No hay block entity / comportamiento** de la máquina: los bloques son decorativos por ahora.
- **`depends` en fabric.mod.json** usa `minecraft ~1.21.1` y loader `>=0.20.1` (ajustar si se decide subir loader).
- **`.gitignore`** del template ignora `run/` etc., bien; pero revisar antes de añadir assets grandes.

## Qué falta (próximos pasos, en orden)
1. **Fase 1 cierre**: añadir loot tables para los 2 bloques, receta básica del Núcleo de la Aguja, y un avance raíz "Bajo la Aguja". Verificar que `./gradlew build` sigue pasando.
2. **Fase 2 — Máquina básica**:
   - Diseñar el multibloque de la "Aguja" (núcleo + brazo/estructura + cabeza de perforación) con block entities.
   - Block entity del Núcleo: almacena energía (usar API de energía de Fabric/TechReborn API o implementación simple propia) y estado (apagada/escaneando/perforando/averiada).
   - Interacción: clic derecho abre GUI básica (menú vanilla/simple) mostrando estado, energía, botón iniciar/detener.
   - Animación visible: al menos movimiento de "descenso" de la aguja (block entity renderer / GeckoLib más adelante) y partículas/sonido.
3. **Fase 3 — Investigación/progresión**: muestras, escaneo por capas, árbol de investigación, recetas desbloqueables.
4. **Fase 4 — Mundo**: biomas/estructuras/criaturas/jefes por fases, transformación del mundo.
5. **Fase 5 — Arte/sonido/pulido**: modelos/animaciones GeckoLib, sonido envolvente, efectos, final.
6. **Fase 6 — Pruebas**: servidor dedicado, rendimiento, balanceo.

## Siguiente paso exacto (para continuar)
**Fase 2 — Máquina básica (empezar aquí):**
1. Crear `BloqueNucleoAguja` (extends Block, implements EntityBlock) y su `NucleoAgujaBlockEntity` (estado: apagada/escaneando/perforando/averiada; energía interna simple; tick server-side).
2. Registrar el BlockEntityType en un `ModBlockEntities`.
3. Hacer que `ModBlocks.NUCLEO_AGUJA` use la nueva clase de bloque (mantener id `nucleo_aguja`).
4. Añadir interacción de clic derecho: por ahora mensaje de estado (chat) como placeholder de GUI.
5. Añadir partículas/sonido básico al activar (server-side trigger).
6. `./gradlew build` y confirmar BUILD SUCCESSFUL.
7. Luego: GUI real (MenuType + Screen), render de bloque (BER) para la aguja, y sistema de energía visible.

## Actualización (cierre Fase 1)
- Añadido: loot tables `nucleo_aguja` y `bloque_maquina` (drop self + survives_explosion).
- Añadido: recetas `nucleo_aguja` (hierro+redstone+bloque de cobre, shaped) y `bloque_maquina` (4 lingotes => 4 bloques).
- Añadido: avance raíz `bajolaaguja:root` (se otorga al obtener un Núcleo de la Aguja) + textos es_es/en_us.
- Verificación: `export JAVA_HOME=/tmp/opencode/jdk-25.0.5.1+2 && ./gradlew build` => **BUILD SUCCESSFUL** (9 tasks: 5 executed, 4 up-to-date). Jar: `build/libs/bajolaaguja-0.1.0.jar`.
- No probado en juego (entorno headless). Falta prueba manual en MC 1.21.1 + Fabric Loader 0.20.1 + Fabric API.
