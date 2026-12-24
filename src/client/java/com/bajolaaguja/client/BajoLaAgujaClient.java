package com.bajolaaguja.client;

import com.bajolaaguja.client.render.NucleoAgujaRenderer;
import com.bajolaaguja.client.render.VigiaAgujaRenderer;
import com.bajolaaguja.client.render.EcoideRenderer;
import com.bajolaaguja.client.model.EcoideModel;
import com.bajolaaguja.registry.ModEntities;
import com.bajolaaguja.client.screen.NucleoAgujaScreen;
import com.bajolaaguja.registry.ModBlockEntities;
import com.bajolaaguja.registry.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BajoLaAgujaClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("bajolaaguja-client");

	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModMenuTypes.NUCLEO_AGUJA, NucleoAgujaScreen::new);
		BlockEntityRenderers.register(ModBlockEntities.NUCLEO_AGUJA, NucleoAgujaRenderer::new);
		EntityRendererRegistry.register(ModEntities.VIGIA_AGUJA, VigiaAgujaRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(EcoideRenderer.CAPA, EcoideModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.ECOIDE, EcoideRenderer::new);
		LOGGER.info("[Bajo la Aguja] Cliente listo. La aguja escucha.");
	}
}
