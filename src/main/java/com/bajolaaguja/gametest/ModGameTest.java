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
		for (String id : new String[] { "muestra_1", "muestra_2", "muestra_3", "archivo_completo" }) {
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

}
