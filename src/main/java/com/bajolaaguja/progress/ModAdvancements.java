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
	public static final ResourceLocation ARBOL_INVESTIGACION = BajoLaAguja.id("arbol_investigacion");
	public static final ResourceLocation VIGIA_CAIDO = BajoLaAguja.id("vigia_caido");
	public static final ResourceLocation BAJO_LA_AGUJA = BajoLaAguja.id("bajo_la_aguja");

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

	public static void nodoInvestigado(ServerPlayer player, Investigacion nodo) {
		if (nodo == Investigacion.SONDEO) {
			otorgar(player, ARBOL_INVESTIGACION, "investigado");
		}
		if (nodo == Investigacion.VIGILIA) {
			otorgar(player, BajoLaAguja.id("llave_del_vigia"), "investigado");
		}
	}

	public static void vigiaDerrotado(ServerPlayer player) {
		otorgar(player, VIGIA_CAIDO, "derrotado");
	}

	public static void finalAlcanzado(ServerPlayer player) {
		otorgar(player, BAJO_LA_AGUJA, "sello");
	}
}
