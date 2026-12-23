package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
	public static final BlockEntityType<NucleoAgujaBlockEntity> NUCLEO_AGUJA =
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, BajoLaAguja.id("nucleo_aguja"),
			BlockEntityType.Builder.of(NucleoAgujaBlockEntity::new, ModBlocks.NUCLEO_AGUJA).build(null));

	public static void register() {
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando block entities.");
	}
}
