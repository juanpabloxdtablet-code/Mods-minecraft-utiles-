package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.network.ToggleNucleoPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class ModNetworking {
	public static void register() {
		PayloadTypeRegistry.playC2S().register(ToggleNucleoPayload.TYPE, ToggleNucleoPayload.CODEC);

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
				level.playSound(null, payload.pos(), SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.7f, pitch);
				player.displayClientMessage(Component.literal("§6[Núcleo de la Aguja] §7Modo cambiado a: §f" + switch (nuevo) {
					case APAGADA -> "Apagada";
					case ESCUCHANDO -> "Escuchando";
					case PERFORANDO -> "Perforando";
					case AVERIADA -> "Averiada";
				}), false);
			});
		});
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando red.");
	}
}
