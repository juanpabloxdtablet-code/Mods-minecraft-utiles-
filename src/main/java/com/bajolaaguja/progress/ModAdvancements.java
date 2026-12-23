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

	/** Otorga el avance de la muestra 1..3 y, si ya están todas, el del archivo completo. */
	public static void muestraDescubierta(ServerPlayer player, int muestra, boolean archivoCompleto) {
		if (muestra >= 1 && muestra <= 3) {
			otorgar(player, BajoLaAguja.id("muestra_" + muestra), "manual");
		}
		if (archivoCompleto) {
			otorgar(player, BajoLaAguja.id("archivo_completo"), "manual");
		}
	}
}
