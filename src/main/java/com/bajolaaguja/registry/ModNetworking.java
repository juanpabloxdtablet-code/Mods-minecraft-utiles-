package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.network.DesbloquearNodoPayload;
import com.bajolaaguja.network.FaseMundoPayload;
import com.bajolaaguja.network.InvestigarPayload;
import com.bajolaaguja.network.ToggleNucleoPayload;
import com.bajolaaguja.progress.FaseMundoData;
import com.bajolaaguja.progress.Investigacion;
import com.bajolaaguja.progress.ModAdvancements;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;

public class ModNetworking {
	public static void register() {
		PayloadTypeRegistry.playC2S().register(ToggleNucleoPayload.TYPE, ToggleNucleoPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(InvestigarPayload.TYPE, InvestigarPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(DesbloquearNodoPayload.TYPE, DesbloquearNodoPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(FaseMundoPayload.TYPE, FaseMundoPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(InvestigarPayload.TYPE, (payload, context) -> {
			context.server().execute(() -> {
				var player = context.player();
				var level = player.level();
				if (!level.isLoaded(payload.pos())) return;
				if (!(level.getBlockEntity(payload.pos()) instanceof NucleoAgujaBlockEntity nucleo)) return;
				if (player.distanceToSqr(payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64.0) return;
				int hallazgo = nucleo.investigar();
				if (hallazgo == 0) {
					player.displayClientMessage(Component.translatable("message.bajolaaguja.nucleo.sin_investigacion"), true);
					return;
				}
				ModAdvancements.muestraDescubierta(player, hallazgo,
					nucleo.getDescubrimientos() >= NucleoAgujaBlockEntity.TOTAL_HALLAZGOS);
				FaseMundoData.evaluar(player.serverLevel(), nucleo.getDescubrimientos(), true,
					Integer.bitCount(nucleo.getMascaraNodos()));
				level.playSound(null, payload.pos(), ModSounds.NUCLEO_PULSO, SoundSource.BLOCKS, 0.7f, 1.6f);
				player.displayClientMessage(Component.translatable("message.bajolaaguja.nucleo.hallazgo",
					Component.translatable("hallazgo.bajolaaguja." + hallazgo)), false);
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(ToggleNucleoPayload.TYPE, (payload, context) -> {
			context.server().execute(() -> {
				var player = context.player();
				var level = player.level();
				if (!level.isLoaded(payload.pos())) return;
				if (!(level.getBlockEntity(payload.pos()) instanceof NucleoAgujaBlockEntity nucleo)) return;
				if (player.distanceToSqr(payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64.0) return;
				NucleoAgujaBlockEntity.Modo nuevo = nucleo.alternarModo();
				float pitch = switch (nuevo) {
					case APAGADA -> 0.7f;
					case ESCUCHANDO -> 1.2f;
					case PERFORANDO -> 0.9f;
					case AVERIADA -> 0.5f;
				};
				level.playSound(null, payload.pos(), com.bajolaaguja.registry.ModSounds.NUCLEO_ACTIVAR, SoundSource.BLOCKS, 0.6f, pitch);
				player.displayClientMessage(Component.translatable("message.bajolaaguja.nucleo.cambio",
					Component.translatable("mode.bajolaaguja." + nuevo.clave())), false);
				if (nuevo != NucleoAgujaBlockEntity.Modo.APAGADA) {
					ModAdvancements.maquinaActivada(player);
					FaseMundoData.evaluar(player.serverLevel(), nucleo.getDescubrimientos(), true,
						Integer.bitCount(nucleo.getMascaraNodos()));
				}
			});
		});

		ServerPlayNetworking.registerGlobalReceiver(DesbloquearNodoPayload.TYPE, (payload, context) -> {
			context.server().execute(() -> {
				var player = context.player();
				var level = player.level();
				if (!level.isLoaded(payload.pos())) return;
				if (!(level.getBlockEntity(payload.pos()) instanceof NucleoAgujaBlockEntity nucleo)) return;
				if (player.distanceToSqr(payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64.0) return;
				if (payload.nodo() < 0 || payload.nodo() >= Investigacion.TOTAL) return;
				Investigacion nodo = Investigacion.values()[payload.nodo()];
				int resultado = nucleo.desbloquearNodo(nodo, player);
				if (resultado == 0) {
					player.displayClientMessage(Component.translatable("message.bajolaaguja.nucleo.sin_nodo"), true);
					return;
				}
				Investigacion.otorgarRecetas(player, nucleo.getMascaraNodos());
				ModAdvancements.nodoInvestigado(player, nodo);
				FaseMundoData.evaluar(player.serverLevel(), nucleo.getDescubrimientos(), true,
					Integer.bitCount(nucleo.getMascaraNodos()));
				level.playSound(null, payload.pos(), ModSounds.NUCLEO_ACTIVAR, SoundSource.BLOCKS, 0.7f, 1.3f + nodo.ordinal() * 0.08f);
				player.displayClientMessage(Component.translatable("message.bajolaaguja.nucleo.nodo",
					Component.translatable("nodo.bajolaaguja." + nodo.id())), false);
			});
		});
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando red.");
	}
}
