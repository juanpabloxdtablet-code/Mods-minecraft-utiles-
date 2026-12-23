package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.block.NucleoAgujaBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
	public static final Block NUCLEO_AGUJA = register("nucleo_aguja",
		new NucleoAgujaBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(4.0f, 12.0f)
			.sound(SoundType.COPPER)
			.requiresCorrectToolForDrops()));

	public static final Block BLOQUE_MAQUINA = register("bloque_maquina",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_GRAY)
			.strength(3.5f, 10.0f)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops()));

	public static final Block BRAZO_AGUJA = register("brazo_aguja",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_ORANGE)
			.strength(3.0f, 10.0f)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops()));

	public static final Block CABEZA_PERFORACION = register("cabeza_perforacion",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_ORANGE)
			.strength(3.0f, 10.0f)
			.sound(SoundType.LANTERN)
			.requiresCorrectToolForDrops()));

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, BajoLaAguja.id(name), block);
	}

	public static void register() {
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando bloques.");
	}
}
