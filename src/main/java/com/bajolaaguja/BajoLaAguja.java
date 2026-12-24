package com.bajolaaguja;

import com.bajolaaguja.registry.ModBlockEntities;
import com.bajolaaguja.registry.ModBlocks;
import com.bajolaaguja.registry.ModEntities;
import com.bajolaaguja.worldgen.EcoBiomeSource;
import com.bajolaaguja.registry.ModItems;
import com.bajolaaguja.registry.ModMenuTypes;
import com.bajolaaguja.registry.ModNetworking;
import com.bajolaaguja.registry.ModSounds;
import com.bajolaaguja.progress.FaseMundoData;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BajoLaAguja implements ModInitializer {
	public static final String MOD_ID = "bajolaaguja";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModEntities.register();
		EcoBiomeSource.register();
		ModBlockEntities.register();
		ModMenuTypes.register();
		ModNetworking.register();
		ModSounds.register();
		ModItems.register();
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
			FaseMundoData.alEntrar(handler.getPlayer()));
		LOGGER.info("[Bajo la Aguja] Máquina despierta. La aguja espera.");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
