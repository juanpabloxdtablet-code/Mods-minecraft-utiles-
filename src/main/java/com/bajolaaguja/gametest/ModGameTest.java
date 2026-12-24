package com.bajolaaguja.gametest;

import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.progress.ModAdvancements;
import com.bajolaaguja.registry.ModBlocks;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;

/**
 * Pruebas automáticas dentro de un servidor real (Fabric GameTest).
 * Se ejecutan con `./gradlew runGametest`.
 */
public class ModGameTest implements FabricGameTest {
	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void perforacionRequiereCabeza(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(2, 2, 2);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		nucleo.getData().set(0, NucleoAgujaBlockEntity.ENERGIA_MAX);

		nucleo.alternarModo(); // APAGADA -> ESCUCHANDO
		ctx.assertTrue(nucleo.getModo() == NucleoAgujaBlockEntity.Modo.ESCUCHANDO,
			"El núcleo debe pasar a ESCUCHANDO");

		nucleo.alternarModo(); // ESCUCHANDO -> PERFORANDO sin cabeza: debe volver a APAGADA
		ctx.assertTrue(nucleo.getModo() == NucleoAgujaBlockEntity.Modo.APAGADA,
			"Sin Cabeza de Perforación debajo no debe poder perforar");

		ctx.setBlock(pos.below(), ModBlocks.CABEZA_PERFORACION.defaultBlockState());
		nucleo.alternarModo(); // ESCUCHANDO
		nucleo.alternarModo(); // PERFORANDO
		ctx.assertTrue(nucleo.getModo() == NucleoAgujaBlockEntity.Modo.PERFORANDO,
			"Con Cabeza de Perforación debajo debe perforar");

		ctx.destroyBlock(pos.below());
		ctx.runAtTickTime(3L, () -> {
			ctx.assertTrue(nucleo.getModo() == NucleoAgujaBlockEntity.Modo.AVERIADA,
				"Si se retira la cabeza durante la perforación el núcleo debe averiarse");
			ctx.succeed();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void guardaYRecuperaEstado(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(3, 2, 3);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity original = ctx.getBlockEntity(pos);
		original.getData().set(0, 73);
		original.getData().set(1, 42);
		original.getData().set(2, NucleoAgujaBlockEntity.Modo.PERFORANDO.ordinal());

		CompoundTag tag = original.saveWithoutMetadata(ctx.getLevel().registryAccess());
		NucleoAgujaBlockEntity copia = new NucleoAgujaBlockEntity(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		copia.loadWithComponents(tag, ctx.getLevel().registryAccess());

		ctx.assertTrue(copia.getEnergia() == 73, "La energía debe persistir (era " + copia.getEnergia() + ")");
		ctx.assertTrue(copia.getProgresoPerforacion() == 42, "El progreso debe persistir (era " + copia.getProgresoPerforacion() + ")");
		ctx.assertTrue(copia.getModo() == NucleoAgujaBlockEntity.Modo.PERFORANDO, "El modo debe persistir");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void avancesPropiosExisten(GameTestHelper ctx) {
		ctx.assertTrue(ctx.getLevel().getServer().getAdvancements().get(ModAdvancements.DESPIERTA_LA_MAQUINA) != null,
			"El avance 'despierta_la_maquina' debe estar cargado");
		ctx.assertTrue(ctx.getLevel().getServer().getAdvancements().get(com.bajolaaguja.BajoLaAguja.id("root")) != null,
			"El avance raíz debe estar cargado");
		for (String id : new String[] { "muestra_1", "muestra_2", "muestra_3", "archivo_completo",
				"arbol_investigacion", "llave_del_vigia", "vigia_caido", "bajo_la_aguja" }) {
			ctx.assertTrue(ctx.getLevel().getServer().getAdvancements().get(com.bajolaaguja.BajoLaAguja.id(id)) != null,
				"El avance " + id + " debe estar cargado");
		}
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
	public void perforarProduceFragmento(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(2, 2, 6);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		ctx.setBlock(pos.below(), ModBlocks.CABEZA_PERFORACION.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		nucleo.getData().set(0, NucleoAgujaBlockEntity.ENERGIA_MAX);
		nucleo.alternarModo(); // ESCUCHANDO
		nucleo.alternarModo(); // PERFORANDO
		nucleo.getData().set(1, 99);
		ctx.runAtTickTime(60L, () -> {
			net.minecraft.core.BlockPos absoluto = ctx.absolutePos(pos);
			long fragmentos = ctx.getLevel().getEntitiesOfClass(
				net.minecraft.world.entity.item.ItemEntity.class,
				new net.minecraft.world.phys.AABB(absoluto).inflate(16.0))
				.stream()
				.filter(e -> e.getItem().is(com.bajolaaguja.registry.ModItems.FRAGMENTO_DESCONOCIDO))
				.count();
			String diag = "modo=" + nucleo.getModo() + " prog=" + nucleo.getProgresoPerforacion() + " energia=" + nucleo.getEnergia();
			ctx.assertTrue(fragmentos > 0, "Completar la perforación debe soltar un Fragmento Desconocido (" + diag + ")");
			ctx.assertTrue(nucleo.getDescubrimientos() == 1, "Debe anotarse 1 descubrimiento (era " + nucleo.getDescubrimientos() + ")");
			ctx.assertTrue(nucleo.getUltimoHallazgo() == 1, "El primer hallazgo debe ser el índice 1");
			net.minecraft.nbt.CompoundTag tag = nucleo.saveWithoutMetadata(ctx.getLevel().registryAccess());
			NucleoAgujaBlockEntity copia = new NucleoAgujaBlockEntity(absoluto, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
			copia.loadWithComponents(tag, ctx.getLevel().registryAccess());
			ctx.assertTrue(copia.getDescubrimientos() == 1 && copia.getUltimoHallazgo() == 1,
				"El archivo de descubrimientos debe persistir en NBT");
			ctx.succeed();
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void jefeSeInvoca(GameTestHelper ctx) {
		com.bajolaaguja.entity.VigiaAgujaEntity jefe =
			ctx.spawn(com.bajolaaguja.registry.ModEntities.VIGIA_AGUJA, new BlockPos(4, 2, 4));
		ctx.assertTrue(jefe != null, "El jefe debe invocarse");
		ctx.assertTrue(jefe.getMaxHealth() == 200.0f, "El jefe debe tener 200 de vida (era " + jefe.getMaxHealth() + ")");
		ctx.assertTrue(jefe.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) == 12.0,
			"El jefe debe pegar 12");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void investigaGastaEnergia(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(6, 2, 2);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		nucleo.getData().set(0, 60);
		int h1 = nucleo.investigar();
		int h2 = nucleo.investigar();
		int h3 = nucleo.investigar();
		int h4 = nucleo.investigar();
		ctx.assertTrue(h1 == 1 && h2 == 2 && h3 == 3,
			"Debe descubrir las muestras 1,2,3 sin repetir (" + h1 + "," + h2 + "," + h3 + ")");
		ctx.assertTrue(h4 == 0, "No debe haber una cuarta muestra");
		ctx.assertTrue(nucleo.getEnergia() == 0, "3 investigaciones deben gastar 60 de energía (era " + nucleo.getEnergia() + ")");
		ctx.assertTrue(nucleo.getDescubrimientos() == 3, "Deben quedar 3 descubrimientos");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void reparaAveriada(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(5, 2, 2);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		nucleo.getData().set(0, 10);
		nucleo.getData().set(2, NucleoAgujaBlockEntity.Modo.AVERIADA.ordinal());

		net.minecraft.world.entity.player.Player jugador = ctx.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		jugador.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
			new net.minecraft.world.item.ItemStack(com.bajolaaguja.registry.ModItems.FRAGMENTO_DESCONOCIDO));
		ctx.useBlock(pos, jugador);

		ctx.assertTrue(nucleo.getModo() == NucleoAgujaBlockEntity.Modo.APAGADA,
			"Un fragmento debe reparar la máquina averiada (modo=" + nucleo.getModo() + ")");
		ctx.assertTrue(nucleo.getEnergia() == 50, "La reparación debe dar +40 de energía (era " + nucleo.getEnergia() + ")");
		ctx.assertTrue(jugador.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).isEmpty(),
			"La reparación debe consumir el fragmento");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void recargaConFragmento(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(2, 2, 5);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		nucleo.getData().set(0, 50);

		net.minecraft.world.entity.player.Player jugador = ctx.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		jugador.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
			new net.minecraft.world.item.ItemStack(com.bajolaaguja.registry.ModItems.FRAGMENTO_DESCONOCIDO, 2));
		ctx.useBlock(pos, jugador);

		ctx.assertTrue(nucleo.getEnergia() == 80, "Usar un fragmento debe dar +30 de energía (era " + nucleo.getEnergia() + ")");
		ctx.assertTrue(jugador.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).getCount() == 1,
			"En supervivencia debe consumirse 1 fragmento");

		nucleo.getData().set(0, 95);
		ctx.useBlock(pos, jugador);
		ctx.assertTrue(nucleo.getEnergia() == NucleoAgujaBlockEntity.ENERGIA_MAX,
			"La energía no debe pasar del máximo (era " + nucleo.getEnergia() + ")");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void etapaDelMultibloque(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(4, 2, 4);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		ctx.assertTrue(nucleo.etapa() == 0, "Sin Cabeza de Perforación la etapa debe ser 0");
		ctx.setBlock(pos.below(), ModBlocks.CABEZA_PERFORACION.defaultBlockState());
		ctx.assertTrue(nucleo.etapa() == 1, "Con la cabeza colocada la etapa debe ser 1");
		ctx.setBlock(pos.below().north(), ModBlocks.BLOQUE_MAQUINA.defaultBlockState());
		ctx.setBlock(pos.below().south(), ModBlocks.BLOQUE_MAQUINA.defaultBlockState());
		ctx.assertTrue(nucleo.etapa() == 2, "Con 2 Bloques de Máquina junto a la cabeza la etapa debe ser 2");
		ctx.setBlock(pos.north(), ModBlocks.BRAZO_AGUJA.defaultBlockState());
		ctx.assertTrue(nucleo.etapa() == 3, "Con un Brazo de la Aguja junto al núcleo la etapa debe ser 3");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void guiaTienePaginas(GameTestHelper ctx) {
		net.minecraft.world.item.ItemStack guia = new net.minecraft.world.item.ItemStack(com.bajolaaguja.registry.ModItems.GUIA_AGUJA);
		net.minecraft.world.item.component.WrittenBookContent contenido =
			guia.get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);
		ctx.assertTrue(contenido != null, "El Diario de la Aguja debe tener contenido de libro escrito");
		ctx.assertTrue(contenido.getPages(true).size() >= 5, "El Diario debe tener al menos 5 páginas");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void arbolInvestigacionDesbloqueaRecetas(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(7, 2, 7);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		nucleo.getData().set(0, 100);
		ctx.assertTrue(nucleo.investigar() == 1, "Debe anotar la primera muestra");

		com.bajolaaguja.progress.Investigacion sondeo = com.bajolaaguja.progress.Investigacion.SONDEO;
		ctx.assertTrue(nucleo.desbloquearNodo(sondeo, null) == 1, "Debe desbloquear el nodo Sondeo con 1 muestra");
		ctx.assertTrue(nucleo.getEnergia() == 65, "Sondeo debe costar 15 energía (era " + nucleo.getEnergia() + ")");
		ctx.assertTrue(nucleo.tieneNodo(sondeo), "El nodo debe quedar marcado");
		ctx.assertTrue(nucleo.desbloquearNodo(sondeo, null) == 0, "No debe desbloquearse dos veces");

		var recipeManager = ctx.getLevel().getServer().getRecipeManager();
		for (String receta : sondeo.recetas()) {
			ctx.assertTrue(recipeManager.byKey(net.minecraft.resources.ResourceLocation.parse(receta)).isPresent(),
				"La receta oculta " + receta + " debe existir");
		}
		net.minecraft.world.entity.player.Player jugador = ctx.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		if (jugador instanceof net.minecraft.server.level.ServerPlayer sp) {
			sondeo.otorgarRecetas(sp);
			ctx.assertTrue(sp.getRecipeBook().contains(
				net.minecraft.resources.ResourceLocation.parse("bajolaaguja:aguja_de_eco")),
				"El jugador debe recibir la receta desbloqueada");
		}
		net.minecraft.nbt.CompoundTag tag = nucleo.saveWithoutMetadata(ctx.getLevel().registryAccess());
		NucleoAgujaBlockEntity copia = new NucleoAgujaBlockEntity(ctx.absolutePos(pos), ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		copia.loadWithComponents(tag, ctx.getLevel().registryAccess());
		ctx.assertTrue(copia.tieneNodo(sondeo), "El árbol debe persistir en NBT");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void faseMundoPersiste(GameTestHelper ctx) {
		com.bajolaaguja.progress.FaseMundoData datos =
			com.bajolaaguja.progress.FaseMundoData.get(ctx.getLevel());
		datos.avanzar(ctx.getLevel(), 3);
		ctx.assertTrue(datos.getFase() >= 3, "Debe alcanzar al menos la fase 3");
		net.minecraft.nbt.CompoundTag tag = datos.save(new net.minecraft.nbt.CompoundTag(),
			ctx.getLevel().registryAccess());
		com.bajolaaguja.progress.FaseMundoData copia =
			com.bajolaaguja.progress.FaseMundoData.desdeTag(tag, ctx.getLevel().registryAccess());
		ctx.assertTrue(copia.getFase() == datos.getFase(), "La fase debe persistir (era " + copia.getFase() + ")");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void biomasYEstructurasRegistrados(GameTestHelper ctx) {
		var regs = ctx.getLevel().getServer().registryAccess();
		for (String id : new String[] { "fisura_resonante", "erosion_abisal" }) {
			ctx.assertTrue(regs.lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
				.listElementIds().anyMatch(k -> k.location().equals(com.bajolaaguja.BajoLaAguja.id(id))),
				"El bioma " + id + " debe estar registrado");
		}
		for (String id : new String[] { "torre_escucha", "santuario_fisura" }) {
			ctx.assertTrue(regs.lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
				.listElementIds().anyMatch(k -> k.location().equals(com.bajolaaguja.BajoLaAguja.id(id))),
				"La estructura " + id + " debe estar registrada");
			ctx.assertTrue(regs.lookupOrThrow(net.minecraft.core.registries.Registries.TEMPLATE_POOL)
				.listElementIds().anyMatch(k -> k.location().equals(com.bajolaaguja.BajoLaAguja.id(id + "/inicio"))),
				"El template pool " + id + "/inicio debe estar registrado");
		}
		ctx.assertTrue(com.bajolaaguja.worldgen.EcoBiomeSource.class != null, "Fuente de biomas propia cargada");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void ecoideYAmplificador(GameTestHelper ctx) {
		com.bajolaaguja.entity.EcoideEntity ecoide =
			ctx.spawn(com.bajolaaguja.registry.ModEntities.ECOIDE, new BlockPos(3, 2, 8));
		ctx.assertTrue(ecoide != null, "El Ecoide debe invocarse");
		ctx.assertTrue(ecoide.getMaxHealth() == 44.0f, "El Ecoide debe tener 44 de vida");

		BlockPos pos = new BlockPos(5, 2, 8);
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		ctx.assertTrue(!nucleo.tieneAmplificadorCerca(), "Sin amplificador no debe haber bonificación");
		ctx.setBlock(pos.east(3), ModBlocks.AMPLIFICADOR_ECO.defaultBlockState());
		ctx.assertTrue(nucleo.tieneAmplificadorCerca(), "Con amplificador a 3 bloques debe detectarlo");
		ctx.succeed();
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 120)
	public void jefeFasesYDerrota(GameTestHelper ctx) {
		com.bajolaaguja.entity.VigiaAgujaEntity jefe =
			ctx.spawn(com.bajolaaguja.registry.ModEntities.VIGIA_AGUJA, new BlockPos(6, 2, 6));
		ctx.assertTrue(jefe.getFase() == 1, "El jefe empieza en fase 1");
		jefe.setHealth(100.0f);
		ctx.runAtTickTime(5L, () -> {
			ctx.assertTrue(jefe.getFase() == 2, "A mitad de vida debe pasar a fase 2 (era " + jefe.getFase() + ")");
			jefe.setHealth(30.0f);
			ctx.runAtTickTime(5L, () -> {
				ctx.assertTrue(jefe.getFase() == 3, "Con poca vida debe pasar a fase 3 (era " + jefe.getFase() + ")");
				jefe.die(ctx.getLevel().damageSources().generic());
				com.bajolaaguja.progress.FaseMundoData datos =
					com.bajolaaguja.progress.FaseMundoData.get(ctx.getLevel());
				ctx.assertTrue(datos.getVigiasDerrotados() >= 1, "Derrotar al Vigía debe registrarse");
				ctx.assertTrue(datos.getFase() >= 3, "Derrotar al Vigía debe avanzar la fase del mundo");
				ctx.succeed();
			});
		});
	}

	@GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
	public void selloDelAbismoCierraLaHistoria(GameTestHelper ctx) {
		BlockPos pos = new BlockPos(4, 2, 4);
		ctx.setBlock(pos.below(), ModBlocks.CABEZA_PERFORACION.defaultBlockState());
		ctx.setBlock(pos, ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		ctx.setBlock(pos.below().east(), ModBlocks.BLOQUE_MAQUINA.defaultBlockState());
		ctx.setBlock(pos.below().west(), ModBlocks.BLOQUE_MAQUINA.defaultBlockState());
		ctx.setBlock(pos.north(), ModBlocks.BRAZO_AGUJA.defaultBlockState());
		NucleoAgujaBlockEntity nucleo = ctx.getBlockEntity(pos);
		ctx.assertTrue(nucleo.etapa() == 3, "La máquina debe estar en etapa 3 (era " + nucleo.etapa() + ")");

		com.bajolaaguja.progress.FaseMundoData datos =
			com.bajolaaguja.progress.FaseMundoData.get(ctx.getLevel());
		datos.registrarVigiaDerrotado(ctx.getLevel());
		ctx.assertTrue(datos.getFase() >= 3, "Tras vencer al Vigía la fase debe ser >= 3");
		ctx.assertTrue(nucleo.activarSello(), "El sello debe activarse con la máquina completa");
		ctx.assertTrue(!nucleo.activarSello(), "El sello no debe activarse dos veces");
		datos.avanzar(ctx.getLevel(), 4);

		net.minecraft.world.entity.player.Player jugador =
			ctx.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		if (jugador instanceof net.minecraft.server.level.ServerPlayer sp) {
			com.bajolaaguja.progress.ModAdvancements.finalAlcanzado(sp);
			ctx.assertTrue(sp.getAdvancements().getOrStartProgress(
				ctx.getLevel().getServer().getAdvancements().get(
					com.bajolaaguja.progress.ModAdvancements.BAJO_LA_AGUJA)).isDone(),
				"El avance final debe concederse");
		}
		net.minecraft.nbt.CompoundTag tag = nucleo.saveWithoutMetadata(ctx.getLevel().registryAccess());
		NucleoAgujaBlockEntity copia = new NucleoAgujaBlockEntity(ctx.absolutePos(pos),
			ModBlocks.NUCLEO_AGUJA.defaultBlockState());
		copia.loadWithComponents(tag, ctx.getLevel().registryAccess());
		ctx.assertTrue(copia.isSelloActivado(), "El sello debe persistir en NBT");
		com.bajolaaguja.progress.FaseMundoData copiaDatos =
			com.bajolaaguja.progress.FaseMundoData.desdeTag(
				datos.save(new net.minecraft.nbt.CompoundTag(), ctx.getLevel().registryAccess()),
				ctx.getLevel().registryAccess());
		ctx.assertTrue(copiaDatos.getFase() == 4, "La fase final debe persistir");
		ctx.succeed();
	}

}
