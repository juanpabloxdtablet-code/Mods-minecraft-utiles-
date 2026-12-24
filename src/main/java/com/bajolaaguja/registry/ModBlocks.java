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


	public static final Block MINERAL_RESONANTE = register("mineral_resonante",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.strength(3.0f, 8.0f)
			.lightLevel(state -> 5)
			.sound(SoundType.AMETHYST)
			.requiresCorrectToolForDrops()));

	public static final Block PIEDRA_FISURA = register("piedra_fisura",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.DEEPSLATE)
			.strength(2.5f, 8.0f)
			.sound(SoundType.STONE)
			.requiresCorrectToolForDrops()));

	public static final Block TIERRA_ECO = register("tierra_eco",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_PURPLE)
			.strength(1.2f, 4.0f)
			.sound(SoundType.MUD)));

	public static final Block CRISTAL_AGUJA = register("cristal_aguja",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.DIAMOND)
			.strength(1.5f, 6.0f)
			.lightLevel(state -> 9)
			.sound(SoundType.AMETHYST)));

	public static final Block BRAZERO_ECO = register("brazero_eco",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.GOLD)
			.strength(3.0f, 9.0f)
			.lightLevel(state -> 14)
			.sound(SoundType.LANTERN)
			.requiresCorrectToolForDrops()));

	public static final Block ROCA_VIGIA = register("roca_vigia",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_PURPLE)
			.strength(4.5f, 12.0f)
			.sound(SoundType.DEEPSLATE)
			.requiresCorrectToolForDrops()));

	public static final Block ENGRANAJE_AGUJA = register("engranaje_aguja",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.METAL)
			.strength(3.5f, 10.0f)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops()));

	public static final Block AMPLIFICADOR_ECO = register("amplificador_eco",
		new Block(BlockBehaviour.Properties.of()
			.mapColor(MapColor.DIAMOND)
			.strength(3.5f, 10.0f)
			.lightLevel(state -> 12)
			.sound(SoundType.AMETHYST)
			.requiresCorrectToolForDrops()));

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, BajoLaAguja.id(name), block);
	}

	public static void register() {
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando bloques.");
	}
}
