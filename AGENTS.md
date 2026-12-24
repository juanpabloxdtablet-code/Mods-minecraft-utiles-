# AGENTS.md — Memoria del proyecto "Bajo la Aguja"

> Lee este archivo antes de trabajar. Actualízalo después de CADA tarea.
> No guardes claves ni contraseñas aquí ni en el repo.

## Visión
Mod para Minecraft Java 1.21.1 (Fabric Loader + Fabric API, Java 21) llamado **Bajo la Aguja** (`bajolaaguja`).
Fantasía: el jugador despierta una máquina de investigación colosal con una aguja que perfora el mundo. La máquina escucha, escanea y aprende. Cada hallazgo la hace crecer y revela que bajo la tierra hay algo que no debía despertarse. Tono: asombro, misterio, tensión.

## Estado actual (fase)
- **Fase 1 (Proyecto base) — COMPLETADA** (compila y tiene contenido mínimo jugable).
- **Fase 2 (Máquina básica) — COMPLETADA** (núcleo con estados/energía/progreso, GUI + red C2S, BER con modelo 3D propio, cabeza de perforación, multibloque por etapas, sonidos propios, i18n, avances y GameTests).
- **Fase 3 (Investigación/progresión) — COMPLETA**: archivo de muestras (máscara de bits), árbol de investigación (5 nodos con recetas ocultas), GUI con pestañas (Estado/Mapa/Muestras/Árbol), avances por nodo y por muestra.
- **Fase 4 (Mundo/criaturas/jefes) — COMPLETA**: 2 biomas propias (`fisura_resonante`, `erosion_abisal`), 2 estructuras (jigsaw: `torre_escucha`, `santuario_fisura`), 7 bloques nuevos + recursos, `EcoideEntity` con modelo propio, jefe `VigiaAgujaEntity` con 3 fases, ondas de resonancia y convocatoria de Ecoides.
- **Fase 5 (arte/sonido/pulido) — EN PROGRESO**: modelo 3D propio del BER del núcleo (cobre/acer cónico, engranaje giratorio, brazos articulados, cristal de eco), efectos de pantalla por fase (cielo/niebla vía mixins), partículas propias, overlay narrativo, config `config/bajolaaguja.json` con reducción de efectos y comando `/bajolaaguja efectos`.
- **Fase 6 (pruebas/rendimiento) — EN PROGRESO**: 16 GameTests (build + runGametest + runServer verificados), balance de energía/costes documentado en AGENTS.md.
- **Final (Fase 5 final)**: el Sello del Abismo completa la máquina, requiere etapa 3 + vencer al Vigía, salta a fase 4 ("Bajo la Aguja") y concede el avance final `bajolaaguja:bajo_la_aguja`.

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
**Fase 2 — cierre / verificación en cliente:**
1. Probar en cliente real (GUI clic normal, botón, shift-clic, cabeza de perforación debajo / avería, descenso del BER, sonidos). Entorno headless: pendiente de prueba visual/manual.
2. Guía rápida en juego (libro/diálogo de pistas) y más avances de pistas.
3. Mejorar renderer con modelo propio (no bloques vanilla) y preparar GeckoLib/animaciones en Fase 5.
4. Ampliar multibloque (columna de bloques de máquina + brazos) y energía real (generador/red).
5. Pasar a Fase 3 (investigación/progresión) SOLO tras validar Fase 2 en juego.

## Actualización (Fase 3 completa — árbol de investigación + Fase 4/5 + finale)
- Árbol de investigación (`com.bajolaaguja.progress.Investigacion`): 5 nodos (`SONDEO`, `RESONANCIA`, `FUNDICION`, `VIGILIA`, `DESPERTAR`) con requisitos de muestras (1,1,2,2,3) y coste de energía (15,20,25,30,40). Desbloquean recetas ocultas entregadas al jugador (`player.awardRecipesByKey`) o directamente (`InvestigarPayload` / `DesbloquearNodoPayload`).
- Nodos persistidos en `NucleoAgujaBlockEntity` (`MascaraNodos` en NBT, sincronizados por `ContainerData` índice 9); el sello (`SelloActivado`) también persiste.
- Nuevos items: `aguja_de_eco` (pico de diamante personalizado, reparable con esencia), `sonda_resonante` (localiza la estructura más cercana de las dos, mensaje `message.bajolaaguja.sonda.*`), `llave_del_vigia` (usa el item para invocar el Vigía en tu posición) y `sello_del_abismo` (aplicar sobre el núcleo requiere etapa 3 + vencer al Vigía; salta a fase 4, efectos finales y avance `bajo_la_aguja`).
- Bloque nuevo: `amplificador_eco` (duplica la recarga pasiva del núcleo cuando está a <=4 bloques); item `amplificador_eco`.
- GUI del núcleo con pestañas: Estado / Mapa / Muestras / Árbol; la pestaña Árbol permite investigar nodos (botones desbloquear o bloqueados según muestras/energía).
- Jefe `VigiaAgujaEntity`: 3 fases según vida (embestida / onda de resonancia que daña y empuja a los jugadores cercanos / invocación de 2-3 Ecoides), mensajes `message.bajolaaguja.vigia.*`, barra de jefe propia y registro de derrota (`vigia_caido`, avanza fase 3).
- `FaseMundoData` (SavedData): fase global 0-4 (`despertar`, `escucha`, `fisura`, `vigilia`, `bajo_la_aguja`) con `FaseMundoPayload` S2C y efectos de cliente por fase (cielo/niebla vía `ClientLevelFaseMixin` y `FogRendererFaseMixin`).
- Cliente: `Config` (`config/bajolaaguja.json`), comando `/bajolaaguja efectos` (reducir/estado/ayuda), `EfectosHud` (partículas de ambiente en fases >=2 y overlay narrativo con el cierre del sello en fase 4).
- Renderer del BER del núcleo reescrito: modelo 3D propio (cobre/acer cónico, engranaje giratorio según el modo, brazos articulados por etapa, cristal de eco que late, aguja que desciende con el progreso, vibración en averiada), textura original `modelo_aguja.png`, partículas propias en cliente.
- Corregido el worldgen de las biomas propias: se quitaron los features de ore de vanilla de `fisura_resonante`/`erosion_abisal` (causan "Feature order cycle" con los biomes de vanilla) y las estructuras ahora declaran explícitamente sus biomas (`["bajolaaguja:fisura_resonante","bajolaaguja:erosion_abisal"]). El tag `#bajolaaguja:tiene_*` dejó de faltar. Los features propios de las biomas (mineral_resonante, cristales_fisura, cristales_superficie) se mantienen.
- Guiía ampliada a 10 páginas (nuevas `guia.bajolaaguja.pagina7..10`); nuevos avances `arbol_investigacion`, `llave_del_vigia`, `vigia_caido`, `bajolaaguja:bajo_la_aguja`.
- GameTests nuevos: `arbolInvestigacionDesbloqueaRecetas`, `faseMundoPersiste`, `biomasYEstructurasRegistrados`, `ecoideYAmplificador`, `jefeFasesYDerrota`, `selloDelAbismoCierraLaHistoria`, `avancesPropiosExisten` ampliado.
- Verificación: `./gradlew build --console=plain --no-configuration-cache` => **BUILD SUCCESSFUL**; `./gradlew runGametest --console=plain --no-configuration-cache` => **All 16 required tests passed :)**; `./gradlew runServer` => `Done (...)` sin errores de datos (solo `No data fixer registered for vigia_aguja`/`ecoide`, benignos).
- Limitación: los biomas propias no generan los ores de vanilla (eliminados para evitar el ciclo de orden de features); falta una prueba visual manual del BER 3D en cliente (headless).
- Corrección de assets detectada en cliente: los blockstates de `brazero_eco`, `cristal_aguja`, `engranaje_aguja`, `mineral_resonante`, `piedra_fisura`, `roca_vigia` y `tierra_eco` referenciaban el modelo sin el namespace `block/`; se añadieron además los modelos/items de `esencia_resonante`, `nucleo_vigia`, `polvo_de_aguja` y los spawn eggs `vigia_aguja_spawn_egg` / `ecoide_spawn_egg` (modelos + texturas 16x16).

## Actualización (Fase 2i — reparación de la máquina averiada)
- `NucleoAgujaBlockEntity.reparar()`: si el modo es AVERIADA, vuelve a APAGADA, resetea el progreso y da +40 de energía.
- Usar un Fragmento Desconocido sobre un núcleo averiado lo repara (mensaje `message.bajolaaguja.nucleo.reparada`); si no está averiado, sigue recargando +30.
- Nueva prueba GameTest `reparaAveriada` (mock player en supervivencia: repara, +40, consume el fragmento).
- Verificación: `./gradlew build` => **BUILD SUCCESSFUL**; `./gradlew runGametest` => `All 8 required tests passed :)`.
- Limitación: sin prueba manual en cliente.

## Actualización (Fase 3 semilla — archivo de descubrimientos)
- `NucleoAgujaBlockEntity` guarda `descubrimientos` y `ultimoHallazgo` (NBT: `Descubrimientos`, `UltimoHallazgo`). Cada perforación completada incrementa el contador y fija el último hallazgo (1..3, ciclando por ahora).
- Sincronizado por `ContainerData` (índices 7 y 8) y mostrado en la GUI (`screen.bajolaaguja.descubrimientos` / `.ultimo`, textos `hallazgo.bajolaaguja.1..3`, es/en).
- El Diario de la Aguja tiene una página 6 sobre el archivo.
- `perforarProduceFragmento` ahora también comprueba: 1 descubrimiento anotado, índice 1, y persistencia NBT tras guardar/cargar.
- Verificación: `./gradlew build` => **BUILD SUCCESSFUL**; `./gradlew runGametest` => `All 7 required tests passed :)`.
- Siguiente paso natural de Fase 3: sustituir el ciclo por un árbol de investigación real (requisitos, desbloqueo de recetas) y una GUI con pestañas de muestras/archivo/árbol.

## Actualización (Fase 2h — bucle de juego: perforar → fragmento → recargar)
- Al completar 100% de perforación, el núcleo ahora **suelta un Fragmento Desconocido** (`ItemEntity`, con pickup delay) además de volver a ESCUCHANDO.
- `NucleoAgujaBlockEntity.recargar(int)`: añade energía limitada al máximo y devuelve cuánta se ganó.
- Clic derecho en el núcleo con un Fragmento Desconocido en la mano: +30 de energía y consume 1 fragmento (en creativo no consume), con sonido y mensaje traducido (`message.bajolaaguja.nucleo.recarga`, es/en).
- Bucle completo: perforar (necesita Cabeza) → obtienes fragmento → recargas con él.
- Nuevas pruebas GameTest: `perforarProduceFragmento` (espera 60 ticks y comprueba el ItemEntity) y `recargaConFragmento` (mock player en supervivencia: +30 y consume 1; no pasa de 100).
- **Error encontrado y corregido en la prueba** (no en el mod): el test comprobaba entidades alrededor de la posición relativa de la estructura; GameTest usa posiciones relativas en `setBlock` pero el mundo es absoluto. Se corrigió con `ctx.absolutePos(pos)`. El diagnóstico (modo/progreso/energía en el mensaje) fue clave.
- Verificación: `./gradlew build` => **BUILD SUCCESSFUL**; `./gradlew runGametest` => `========= 7 GAME TESTS COMPLETE IN 1.814 s ...` / `All 7 required tests passed :)` / `BUILD SUCCESSFUL`.
- Limitaciones: el BER de la aguja sigue siendo placeholder con bloques vanilla; no hay prueba manual en cliente (GUI/visual); el fragmento no tiene aún uso de investigación (Fase 3).

## Actualización (Fase 2g — evolución del multibloque por etapas)
- `NucleoAgujaBlockEntity.etapa()`: 0 = sin Cabeza de Perforación; 1 = cabeza colocada; 2 = cabeza + al menos 2 Bloque de Máquina alrededor. Se sincroniza por `ContainerData` (índice 6) y se muestra en la GUI (`screen.bajolaaguja.etapa`, es/en).
- La etapa 2 mejora la máquina: +2 de recarga pasiva (en vez de +1) y +2 de progreso de perforación por tick de trabajo (en vez de +1).
- Nueva prueba GameTest `etapaDelMultibloque` (0 → 1 → 2 al añadir cabeza y 2 revestimientos).
- Verificación: `./gradlew build` => **BUILD SUCCESSFUL**; `./gradlew runGametest` => `All 5 required tests passed :)` (`build/junit.xml`, 5 testcases).
- Limitación: la GUI no se ha visto en cliente real; el valor de etapa se verifica en servidor por la prueba.

## Actualización (Fase 2f — guía en juego: Diario de la Aguja)
- Añadido item `guia_aguja` ("Diario de la Aguja") en la pestaña creativa, con `WrittenBookContent` de 5 páginas (Componentes traducibles `guia.bajolaaguja.pagina1..5`, es/en) que explican activación, multibloque, energía y una pista de lore.
- Textura 16x16 propia (`textures/item/guia_aguja.png`) y modelo `item/guia_aguja`.
- Nueva prueba GameTest `guiaTienePaginas` (item registrado + contenido de libro con >=5 páginas).
- Verificación: `./gradlew build` => **BUILD SUCCESSFUL**; `./gradlew runGametest` => `All 4 required tests passed :)` (`build/junit.xml` con 4 testcases).
- Limitación: el libro no se ha abierto en un cliente real (headless); el contenido de las páginas es traducible y se resuelve en el cliente al abrirlo.

## Actualización (Fase 2e — pruebas automáticas en servidor real + avance de activación)
- Añadido **Fabric GameTest** (`src/main/java/com/bajolaaguja/gametest/ModGameTest.java`) y run config `runGametest` en `build.gradle` (entrypoint `fabric-gametest` en `fabric.mod.json`). No requiere cliente/GUI: arranca un servidor de pruebas real.
- Pruebas (3, todas pasan):
  1. `perforacionRequiereCabeza`: sin Cabeza de Perforación debajo, alternar a PERFORANDO devuelve a APAGADA; con cabeza permite PERFORANDO; al retirarla durante la perforación el ticker pasa a AVERIADA en <=3 ticks.
  2. `guardaYRecuperaEstado`: NBT persiste modo, energía y progreso.
  3. `avancesPropiosExisten`: los avances `root` y `despierta_la_maquina` se cargan en el servidor.
- Añadido avance `despierta_la_maquina` (frame goal, trigger `minecraft:impossible`) otorgado desde código (`com.bajolaaguja.progress.ModAdvancements`) al activar el núcleo desde el bloque o desde la GUI.
- Eliminado método muerto `nombreModo` de `NucleoAgujaBlock`.
- Verificación build: `./gradlew build --console=plain` => **BUILD SUCCESSFUL**.
- Verificación gametest: `./gradlew runGametest --console=plain` => `========= 3 GAME TESTS COMPLETE IN 1.292 s ======================` / `All 3 required tests passed :)` / `BUILD SUCCESSFUL` (reporte en `build/junit.xml`).
- Limitaciones: el código de prueba vive en el source set principal (se empaqueta en el jar); moverlo a un source set `gametest` propio es una mejora pendiente. Sigue sin prueba manual de GUI/cliente.

## Actualización (Fase 2d — sonidos propios, mensajes translatables, cabeza de perforación)
- Añadidos 4 sonidos .ogg originales generados con síntesis (ffmpeg/libvorbis): `activar`, `pulso`, `perforar`, `averia` + `sounds.json` (subtítulos es/en) y `ModSounds` registrado.
- Todos los sonidos de la máquina usan ahora eventos propios; mensajes de estado/cambio de modo y GUI usan claves `message.bajolaaguja.*` / `mode.bajolaaguja.*` / `screen.bajolaaguja.*` (es_es/en_us).
- Añadido bloque construible `cabeza_perforacion` (textura 16x16 propia, modelo/blockstate, loot table, receta, pestaña creativa, lang es/en).
- Multibloque mínimo: `NucleoAgujaBlockEntity.alternarModo()` solo permite `PERFORANDO` si hay `CABEZA_PERFORACION` inmediatamente debajo; si se retira durante la perforación, pasa a `AVERIADA` con sonido propio.
- Error encontrado y corregido: al reescribir `NucleoAgujaBlockEntity.java` se dejó el archivo vacío / con duplicados; se restauró desde `git show HEAD:...` y se reaplicaron cambios de forma incremental, verificando con `compileJava`.
- Verificación build: `./gradlew build --console=plain` (JDK 25) => **BUILD SUCCESSFUL**.
- Verificación servidor: `runServer` cargó mod, registró `sonidos` y llegó a `Done (3.041s)! For help, type "help"` (ver logs de esta iteración).
- Verificación **cliente real (headless Xvfb, sin interacción manual)**: `DISPLAY=:99 ./gradlew runClient` cargó el mod completamente y abrió recursos/atlases:
  - `[Render thread/INFO] (bajolaaguja) ... Registrando bloques/block entities/menús/red/sonidos/items` y `Máquina despierta. La aguja espera.`
  - `[Render thread/INFO] (bajolaaguja-client) [Bajo la Aguja] Cliente listo. La aguja escucha.`
  - `Created: ... textures/atlas/...` (atlas de bloques/GUI cargados), `LWJGL version 3.3.3-snapshot`.
  - Único error del entorno: `Failed to open OpenAL device` (sin dispositivo de audio en la máquina); no hay `Missing sound for event: bajolaaguja:*` (solo faltan 2 sonidos vanilla de goat horn).
- Limitaciones: no probada interacción manual (clic derecho/GUI/botón/BER en pantalla) ni audio audible (sin OpenAL). Renderer sigue usando bloques vanilla como placeholder. No hay avance de activación ni red de energía real ni brazos/engranajes todavía.

## Actualización (Fase 2c — botón GUI + paquete red + renderer aguja)
- Añadido payload C2S `ToggleNucleoPayload` (Fabric networking) y `ModNetworking` para alternar modo desde GUI con validación de distancia/carga.
- `NucleoAgujaMenu` ampliado (ContainerData con pos) para que la screen sepa el bloque objetivo; botón "Alternar modo" en `NucleoAgujaScreen` envía el paquete.
- Añadido `NucleoAgujaRenderer` (BER): dibuja una aguja/indicador que desciende según progreso (placeholder visual con bloques vanilla; reemplazo por modelo propio/GeckoLib en Fase 5).
- Registrado renderer en cliente y networking en common init.
- Verificación build: `./gradlew build --console=plain` (JDK 25) => **BUILD SUCCESSFUL**.
- Verificación servidor: `runServer` llegó a `Done` con:
  - `[Bajo la Aguja] Registrando bloques/block entities/menús/red/items` y `Máquina despierta. La aguja espera.`
  - `Done (5.261s)! For help, type "help"`
- Limitaciones: no probado en cliente real (GUI visual, botón y BER). Renderer usa bloques vanilla como placeholder (no asset original final). Mensajes siguen parcialmente literales.

## Actualización (Fase 2b — GUI real básica + sync por ContainerData)
- Añadido `NucleoAgujaMenu` (MenuType + ContainerData 3 campos: energía, progreso, modo) y `ModMenuTypes`.
- `NucleoAgujaBlockEntity` implementa `MenuProvider`; expone datos sincronizados al cliente.
- `NucleoAgujaBlock`: clic normal abre GUI; shift+clic alterna modo (control rápido).
- Cliente: `NucleoAgujaScreen` (pantalla propia dibujada, muestra modo/energía/progreso) registrada en `BajoLaAgujaClient`.
- Lang actualizado con claves de pantalla (es_es/en_us).
- Verificación: `./gradlew build --console=plain` (JDK 25) => **BUILD SUCCESSFUL**.
- Verificación servidor: `./gradlew runServer` => mod cargó y llegó a `Done` con líneas:
  - `[Bajo la Aguja] Registrando bloques.`
  - `[Bajo la Aguja] Registrando block entities.`
  - `[Bajo la Aguja] Registrando menús.`
  - `[Bajo la Aguja] Registrando items y pestaña creativa.`
  - `[Bajo la Aguja] Máquina despierta. La aguja espera.`
  - `Done (3.297s)! For help, type "help"`
- Limitaciones: GUI no probada visualmente en cliente (headless). Sin botón de toggle en GUI (aún usa shift-clic). Sin multibloque/aguja animada visible. Mensajes de chat aún literales.

## Actualización (cierre Fase 1)
- Añadido: loot tables `nucleo_aguja` y `bloque_maquina` (drop self + survives_explosion).
- Añadido: recetas `nucleo_aguja` (hierro+redstone+bloque de cobre, shaped) y `bloque_maquina` (4 lingotes => 4 bloques).
- Añadido: avance raíz `bajolaaguja:root` (se otorga al obtener un Núcleo de la Aguja) + textos es_es/en_us.
- Verificación: `export JAVA_HOME=/tmp/opencode/jdk-25.0.5.1+2 && ./gradlew build` => **BUILD SUCCESSFUL**. Jar: `build/libs/bajolaaguja-0.1.0.jar`.

## Actualización (Fase 2 — núcleo funcional mínimo, verificado en servidor)
- Añadido `NucleoAgujaBlockEntity` (server-side): modos `APAGADA/ESCUCHANDO/PERFORANDO/AVERIADA`, energía interna (0-100, recarga pasiva lenta), progreso de perforación, consumo por tick, transición a averiada sin energía, guardado NBT.
- Añadido `NucleoAgujaBlock` (EntityBlock): clic derecho alterna modo (shift = solo consulta), muestra estado en chat; ticker server-side; sonido de palanca.
- Efectos server-side: partículas (sonic_boom/electric_spark en escucha, smoke/crit en perforación) y sonidos vanilla (beacon ambient, grindstone, item break).
- Añadido `ModBlockEntities` y registro en `BajoLaAguja`; `ModBlocks` ahora usa `NucleoAgujaBlock` para `nucleo_aguja` (id mantenido).
- Idiomas actualizados (claves de mensajes/modos en es_es/en_us).
- Verificación build: `./gradlew build --console=plain` con JDK 25 (`/tmp/opencode/jdk-25.0.5.1+2`) => **BUILD SUCCESSFUL**.
- Verificación servidor (smoke test real): `./gradlew runServer` cargó el mod y llegó a `Done`.
  Evidencia de log:
  - `[Bajo la Aguja] Registrando bloques.`
  - `[Bajo la Aguja] Registrando block entities.`
  - `[Bajo la Aguja] Registrando items y pestaña creativa.`
  - `[Bajo la Aguja] Máquina despierta. La aguja espera.`
  - `Done (3.782s)! For help, type "help"`
- Limitaciones honestas: NO probado en cliente GUI (entorno headless). No hay GUI real, no hay multibloque/aguja visible animada, no hay paquetes de sync, no hay sonidos propios. La interacción de clic derecho/partículas requiere prueba manual en juego.

## Actualización (Fase 2j — Brazo de la Aguja y etapa 3)
- Nuevo bloque/item `brazo_aguja` ("Brazo de la Aguja"): textura 16x16 propia, blockstate/modelo, loot table, receta (2 por crafteo) y pestaña creativa.
- `etapa()` amplía a 3: etapa 2 + al menos un Brazo de la Aguja junto al núcleo. Bonificaciones por etapa: recarga `max(1, etapa)` y progreso `max(1, etapa)` por tick de trabajo.
- GUI muestra `Etapa: X/3`.
- GameTest `etapaDelMultibloque` amplía a 0 → 1 → 2 → 3.
- Verificación: `./gradlew build` => **BUILD SUCCESSFUL**; `./gradlew runGametest` => `All 8 required tests passed :)`.
- Limitación: el brazo es un bloque cúbico placeholder (sin modelo de brazo real); la etapa 3 solo se ha verificado en servidor.

## Actualización (Fase 2k — PRIMERA VERIFICACIÓN VISUAL REAL EN CLIENTE)
- Se arrancó el cliente real en Xvfb (`DISPLAY=:99 ./gradlew runClient --args="--quickPlaySingleplayer mundo"`) y se capturaron pantallas con `ffmpeg -f x11grab`. La automatización de clics/teclas se hizo con un mini controlador Java AWT Robot (`/tmp/opencode/robot/RobotCli.java`, fuera del repo) porque no hay `xdotool`.
- Escena montada con un datapack de mundo (`run/saves/mundo/datapacks/escena`, fuera del repo): coloca núcleo, cabeza, 2 bloques de máquina y brazo, y da el Diario.
- **Verificado visualmente**:
  - El cliente MC 1.21.1/Fabric (modded) arranca y renderiza.
  - Los bloques propios se ven en el mundo con sus texturas.
  - Clic derecho en el Núcleo abre la GUI propia ("Needle Core", modo, energía 100/100, progreso, etapa 2/3, descubrimientos, botón).
  - El botón "Toggle mode" envía el paquete C2S y el servidor cambia el modo (OFF → LISTENING → DRILLING) con mensaje en chat.
  - El avance `despierta_la_maquina` se muestra en pantalla ("Goal Reached! Wake the Needle").
- **Fallo visual encontrado y corregido**: la línea de descubrimientos se solapaba con el botón; se rehízo el layout de `NucleoAgujaScreen` (imageHeight 160, botón en y+126, ayuda en y+148). Verificado con nueva captura: sin solapes.
- Limitaciones: el BER de la aguja no se distingue desde la vista del bloque (placeholder dentro del bloque); no hay audio (OpenAL no disponible en Xvfb). El datapack y el robot son herramientas de prueba, no forman parte del mod.

## Actualización (Fase 3b — muestras únicas en el archivo)
- El archivo usa ahora una máscara de bits `mascaraHallazgos` (NBT `MascaraHallazgos`) con `TOTAL_HALLAZGOS = 3`: cada perforación anota la siguiente muestra no descubierta (sin repetir) en `anotarHallazgo()`.
- `getDescubrimientos()` = número de bits; `getUltimoHallazgo()` = índice 1..3 de la última muestra.
- Verificación: `./gradlew build --no-configuration-cache` => BUILD SUCCESSFUL; `./gradlew runGametest --no-configuration-cache` => `All 8 required tests passed :)`.
- **Nota de entorno**: tras el reinicio de la máquina por el resize, la caché de configuración de Gradle quedó inválida (`release version 21 not supported`). Solución: usar `--no-configuration-cache` (o borrar `.gradle/configuration-cache`).

## Actualización (Fase 3c — botón Investigar)
- `NucleoAgujaBlockEntity.investigar()`: gasta `COSTE_INVESTIGAR = 20` de energía y anota la siguiente muestra; devuelve 1..3 o 0 si no hay muestras nuevas o falta energía.
- Nuevo payload C2S `InvestigarPayload` registrado en `ModNetworking` con las mismas validaciones (chunk cargado, block entity, distancia <= 8).
- La GUI tiene dos botones: "Alternar modo" e "Investigar" (64 px cada uno).
- Mensajes `message.bajolaaguja.nucleo.hallazgo` y `.sin_investigacion` (es/en); suena el pulso propio al descubrir.
- GameTest `investigaGastaEnergia`: descubre 1,2,3 sin repetir, la cuarta no existe y gasta 60 de energía.
- Verificación: `./gradlew build --no-configuration-cache` => BUILD SUCCESSFUL; `./gradlew runGametest --no-configuration-cache` => `All 9 required tests passed :)`.
- **Verificado visualmente en cliente** (Xvfb + capturas): la GUI muestra los dos botones ("Toggle mode" / "Research"); al pulsar Research la energía bajó de 100 a 84 y apareció `Discoveries: 1` + `Last find: Echo under the stone`. Capturas adjuntas al chat como proof (`gui6_mundo.png`, `gui6.png`, `gui7.png`).

## Actualización (Fase 3d — avances de muestras y archivo completo)
- Cuatro avances nuevos encadenados: `muestra_1` → `muestra_2` → `muestra_3` → `archivo_completo` (este último `goal`), con textos es/en.
- `ModAdvancements.muestraDescubierta(player, muestra, archivoCompleto)` se llama desde el manejador C2S de `InvestigarPayload`.
- GameTest `avancesPropiosExisten` comprueba que los 6 avances propios cargan en el servidor.
- Verificación: `./gradlew build --no-configuration-cache` => BUILD SUCCESSFUL; `./gradlew runGametest --no-configuration-cache` => `All 9 required tests passed :)`.

## Actualización (Fase 4a — primer jefe: Vigía de la Aguja)
- Nueva entidad `bajolaaguja:vigia_aguja` (`com.bajolaaguja.entity.VigiaAgujaEntity`): extiende `Zombie` (IA vanilla por ahora), 200 de vida, 12 de ataque, 8 de armadura, barra de jefe propia (`ServerBossEvent`) visible para los jugadores cercanos.
- Registro `ModEntities` (+ `FabricDefaultAttributeRegistry`), huevo de invocación en la pestaña creativa, renderer cliente `VigiaAgujaRenderer` (modelo de zombi con textura propia 64x64 `textures/entity/vigia_aguja.png`) registrado con `EntityRendererRegistry` de Fabric.
- Textos es/en: `entity.bajolaaguja.vigia_aguja` = "Vigía de la Aguja" / "Needle Watcher".
- GameTest `jefeSeInvoca`: lo invoca en el mundo de pruebas y comprueba 200 de vida y 12 de daño.
- Verificación: `./gradlew build --no-configuration-cache` => BUILD SUCCESSFUL; `./gradlew runGametest --no-configuration-cache` => `All 10 required tests passed :)`.
- Limitaciones: comportamiento propio del jefe (fases, ataques especiales), sonidos, loot table y animaciones aún pendientes; el modelo reutiliza la geometría de zombi hasta la fase de arte.
- **Verificado visualmente en cliente**: la barra de jefe "Needle Watcher" aparece en pantalla y el Vigía se ve en el mundo (capturas `jefe1.png`/`jefe6.png` adjuntas como proof). Se añadió `.fireImmune()` porque el jefe (IA de zombi) se quemaba con el sol de día.

## HANDOFF DETALLADO (para continuar sin preguntar)

Estado real: la máquina básica funciona y está probada en servidor (`./gradlew runGametest`, 8 pruebas). El mod NO está terminado: faltan las fases 3 (completa), 4, 5 y 6.

### Cómo trabajar aquí
- Compilar: `export JAVA_HOME=/tmp/opencode/jdk-25.0.5.1+2 && export PATH=$JAVA_HOME/bin:$PATH && ./gradlew build --console=plain`
- Probar lógica: `./gradlew runGametest --console=plain` (necesita `build/gametest/eula.txt` con `eula=true`; el runDir se crea solo). Reporte: `build/junit.xml`.
- Cliente headless (para comprobar que arranca, no para ver): `Xvfb :99 -screen 0 1280x720x24 &` y `DISPLAY=:99 ./gradlew runClient`. Sin OpenAL no hay audio.
- Tras cada avance: `./gradlew build` + `runGametest`, actualizar este archivo y commit/push.

### Fase 2 (cerrar)
1. Renderer propio: `src/client/java/com/bajolaaguja/client/render/NucleoAgujaRenderer.java` usa bloques vanilla. Sustituir por modelo JSON propio + `BlockEntityRenderer` con vértices, o integrar GeckoLib (`modImplementation geckolib` para Fabric 1.21.1) cuando exista modelo.
2. Brasos/engranajes: nuevos bloques `brazo_aguja`, `engranaje_aguja` en `ModBlocks`/`ModItems` + blockstates/models/texturas + etapa 3 en `NucleoAgujaBlockEntity.etapa()`.
3. Prueba manual en cliente (pendiente, requiere GUI): abrir GUI con clic derecho, pulsar botón, ver descenso de aguja, oír sonidos.

### Fase 3 (investigación/progresión)
- Sustituir el ciclo de `ultimoHallazgo` (en `NucleoAgujaBlockEntity`) por muestras reales: `enum Muestra` o registro datapack con id, texto, requisitos.
- Archivo persistente: guardar la lista de muestras descubiertas en NBT (por ejemplo `ListTag`).
- GUI con pestañas (Mapa / Muestras / Archivo / Árbol) en `NucleoAgujaScreen`; ampliar `NucleoAgujaMenu` + `ContainerData` o usar un payload S2C con los datos del archivo.
- Árbol de investigación: nodos con coste en muestras que desbloquean recetas. Desbloqueo de recetas en 1.21: dar una receta "escondida" al jugador (`player.awardRecipesByKey(...)` / `ServerRecipeBook.addRecipes`) o usar avances de receta como requisito.
- Nuevas recetas desbloqueables en `src/main/resources/data/bajolaaguja/recipe/`.
- Aceptación: un GameTest que simule perforar N veces y compruebe que el archivo crece, persiste y desbloquea algo.

### Fase 4 (mundo)
- Bioma propio + estructura: `data/bajolaaguja/worldgen/biome/*.json`, `worldgen/structure/*.json`, estructura NBT (`structure/*.nbt`), `data/minecraft/tags/worldgen/biome/has_structure/...`.
- Transformación por fases: efectos client-side (niebla/cielo/color) en `BajoLaAgujaClient` según progreso global (guardar progreso en un `SavedData` del servidor y sincronizarlo).
- Criaturas: `EntityType`, `Mob` con IA propia, modelo/renderer, loot, huevo de spawn. Jefes: entidad jefe con fases y barra de jefe (`ServerBossEvent`).
- Aceptación: GameTest de spawn/IA básica y `runServer` sin errores de carga de worldgen.

### Fase 5 (arte/sonido/final)
- Modelos/animaciones GeckoLib, partículas propias, efectos de pantalla, sonidos envolventes, final memorable (avance + secuencia).
- Opciones de reducción de efectos: pantalla de configuración propia o `config/bajolaaguja.json` leído en cliente.

### Fase 6 (pruebas/rendimiento)
- Ejecutar `runServer` y `runClient` repetidamente, revisar logs (`Missing sound`, `Exception`).
- Revisar que los tickers no hagan trabajo costoso por tick (el ticker del núcleo usa `getGameTime() % 20/40`, bien).
- Balance: energía/costes/velocidad de perforación en `NucleoAgujaBlockEntity` (constantes `ENERGIA_MAX`, `COSTE_ESCUCHA`, `COSTE_PERFORACION`, recarga +1/+2, progreso +1/+2).
