package com.bajolaaguja.progress;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Árbol de investigación de Bajo la Aguja.
 * Cada nodo exige haber anotado un número de muestras y gastar energía del núcleo;
 * a cambio desbloquea recetas ocultas (entregadas al jugador mediante el Recipe Book).
 */
public enum Investigacion {
	SONDEO("sondeo", 1, 15, "bajolaaguja:aguja_de_eco", "bajolaaguja:polvo_de_aguja"),
	RESONANCIA("resonancia", 1, 20, "bajolaaguja:sonda_resonante"),
	FUNDICION("fundicion", 2, 25, "bajolaaguja:amplificador_eco", "bajolaaguja:engranaje_aguja"),
	VIGILIA("vigilia", 2, 30, "bajolaaguja:llave_del_vigia"),
	DESPERTAR("despertar", 3, 40, "bajolaaguja:sello_del_abismo");

	public static final int TOTAL = values().length;

	private final String id;
	private final int muestraRequerida;
	private final int costeEnergia;
	private final List<String> recetas;

	Investigacion(String id, int muestraRequerida, int costeEnergia, String... recetas) {
		this.id = id;
		this.muestraRequerida = muestraRequerida;
		this.costeEnergia = costeEnergia;
		this.recetas = List.of(recetas);
	}

	public String id() { return id; }
	public int muestraRequerida() { return muestraRequerida; }
	public int costeEnergia() { return costeEnergia; }
	public List<String> recetas() { return recetas; }
	public int bit() { return 1 << ordinal(); }

	public static int mascaraDe(Investigacion nodo) { return nodo.bit(); }
	public static boolean estaDesbloqueado(int mascara, Investigacion nodo) {
		return (mascara & nodo.bit()) != 0;
	}

	/** Entrega al jugador las recetas ocultas correspondientes a este nodo. */
	public void otorgarRecetas(ServerPlayer player) {
		otorgarRecetas(player, bit());
	}

	/** Entrega al jugador todas las recetas de los nodos incluidos en la máscara. */
	public static void otorgarRecetas(ServerPlayer player, int mascara) {
		List<ResourceLocation> claves = new ArrayList<>();
		for (Investigacion nodo : values()) {
			if (!estaDesbloqueado(mascara, nodo)) continue;
			for (String id : nodo.recetas()) {
				ResourceLocation clave = ResourceLocation.parse(id);
				if (player.server.getRecipeManager().byKey(clave).isPresent() && !claves.contains(clave)) {
					claves.add(clave);
				}
			}
		}
		if (!claves.isEmpty()) {
			player.awardRecipesByKey(claves);
		}
	}
}
