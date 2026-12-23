package com.bajolaaguja.progress;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Otorga avances propios desde código cuando ocurre un evento que no tiene trigger vanilla.
 */
public final class ModAdvancements {
	public static final ResourceLocation DESPIERTA_LA_MAQUINA = BajoLaAguja.id("despierta_la_maquina");

	private ModAdvancements() {
	}

	public static void otorgar(ServerPlayer player, ResourceLocation id, String criterio) {
		AdvancementHolder holder = player.server.getAdvancements().get(id);
		if (holder != null) {
			player.getAdvancements().award(holder, criterio);
		}
	}

	public static void maquinaActivada(ServerPlayer player) {
		otorgar(player, DESPIERTA_LA_MAQUINA, "activada");
	}
}
