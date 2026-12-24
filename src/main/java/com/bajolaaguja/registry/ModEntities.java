package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.entity.VigiaAgujaEntity;
import com.bajolaaguja.entity.EcoideEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
	public static final EntityType<VigiaAgujaEntity> VIGIA_AGUJA = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		BajoLaAguja.id("vigia_aguja"),
		EntityType.Builder.of(VigiaAgujaEntity::new, MobCategory.MONSTER)
			.sized(0.7f, 2.1f)
			.fireImmune()
			.clientTrackingRange(10)
			.build("vigia_aguja"));

	public static final EntityType<EcoideEntity> ECOIDE = Registry.register(
		BuiltInRegistries.ENTITY_TYPE,
		BajoLaAguja.id("ecoide"),
		EntityType.Builder.of(EcoideEntity::new, MobCategory.MONSTER)
			.sized(0.8f, 1.7f)
			.clientTrackingRange(10)
			.build("ecoide"));

	public static void register() {
		FabricDefaultAttributeRegistry.register(VIGIA_AGUJA, VigiaAgujaEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ECOIDE, EcoideEntity.createAttributes());
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando entidades.");
	}
}
