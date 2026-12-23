package com.bajolaaguja.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BajoLaAgujaClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("bajolaaguja-client");

	@Override
	public void onInitializeClient() {
		LOGGER.info("[Bajo la Aguja] Cliente listo. La aguja escucha.");
	}
}
