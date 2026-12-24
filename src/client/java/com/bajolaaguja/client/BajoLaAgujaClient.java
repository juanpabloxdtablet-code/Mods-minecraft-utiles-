package com.bajolaaguja.client;

import com.bajolaaguja.client.render.NucleoAgujaRenderer;
import com.bajolaaguja.client.render.VigiaAgujaRenderer;
import com.bajolaaguja.client.render.EcoideRenderer;
import com.bajolaaguja.client.model.EcoideModel;
import com.bajolaaguja.network.FaseMundoPayload;
import com.bajolaaguja.registry.ModEntities;
import com.bajolaaguja.client.screen.NucleoAgujaScreen;
import com.bajolaaguja.registry.ModBlockEntities;
import com.bajolaaguja.registry.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BajoLaAgujaClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("bajolaaguja-client");

	@Override
	public void onInitializeClient() {
		Config.cargar();
		MenuScreens.register(ModMenuTypes.NUCLEO_AGUJA, NucleoAgujaScreen::new);
		BlockEntityRenderers.register(ModBlockEntities.NUCLEO_AGUJA, NucleoAgujaRenderer::new);
		EntityRendererRegistry.register(ModEntities.VIGIA_AGUJA, VigiaAgujaRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(EcoideRenderer.CAPA, EcoideModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.ECOIDE, EcoideRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(FaseMundoPayload.TYPE,
			(payload, context) -> context.client().execute(() ->
				FaseCliente.aplicar(payload.fase(), payload.vigiasDerrotados())));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FaseCliente.reiniciar());
		EfectosHud.registrar();
		registrarComandos();
		LOGGER.info("[Bajo la Aguja] Cliente listo. La aguja escucha.");
	}

	private void registrarComandos() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) -> {
			dispatcher.register(ClientCommandManager.literal("bajolaaguja")
				.then(ClientCommandManager.literal("efectos")
					.then(ClientCommandManager.literal("reducir")
						.executes(ctx -> {
							Config cfg = Config.get();
							cfg.reducirEfectos = !cfg.reducirEfectos;
							cfg.guardar();
							ctx.getSource().sendFeedback(Component.translatable(
								"message.bajolaaguja.config.reducir", cfg.reducirEfectos));
							return 1;
						}))
					.executes(ctx -> {
						Config cfg = Config.get();
						ctx.getSource().sendFeedback(Component.translatable(
							"message.bajolaaguja.config.estado",
							FaseCliente.fase, cfg.reducirEfectos, cfg.nieblaPorFase));
						return 1;
					}))
				.executes(ctx -> {
					ctx.getSource().sendFeedback(Component.translatable(
						"message.bajolaaguja.config.ayuda"));
					return 1;
				}));
		});
	}
}
