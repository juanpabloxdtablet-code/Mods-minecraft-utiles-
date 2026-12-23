package com.bajolaaguja.client;

import com.bajolaaguja.client.screen.NucleoAgujaScreen;
import com.bajolaaguja.registry.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BajoLaAgujaClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("bajolaaguja-client");

	@Override
	public void onInitializeClient() {
		MenuScreens.register(ModMenuTypes.NUCLEO_AGUJA, NucleoAgujaScreen::new);
		LOGGER.info("[Bajo la Aguja] Cliente listo. La aguja escucha.");
	}
}
