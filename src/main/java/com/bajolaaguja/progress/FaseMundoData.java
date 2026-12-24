package com.bajolaaguja.progress;

import com.bajolaaguja.network.FaseMundoPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.List;

/**
 * Progreso global del mundo: la Aguja despierta por fases y transforma el cielo,
 * la niebla y el paisaje a medida que el jugador descubre, investiga y vence al Vigía.
 */
public class FaseMundoData extends SavedData {
	private static final String ID = "bajolaaguja_fase";
	private int fase = 0;
	private int vigiasDerrotados = 0;
	private int perforaciones = 0;

	public static final String[] NOMBRES = { "despertar", "escucha", "fisura", "vigilia", "bajo_la_aguja" };

	public FaseMundoData() { }

	public static FaseMundoData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(
			new Factory<>(FaseMundoData::new, FaseMundoData::load, net.minecraft.util.datafix.DataFixTypes.LEVEL), ID);
	}

	public static FaseMundoData desdeTag(CompoundTag tag, HolderLookup.Provider registries) {
		return load(tag, registries);
	}

	private static FaseMundoData load(CompoundTag tag, HolderLookup.Provider registries) {
		FaseMundoData data = new FaseMundoData();
		data.fase = Math.max(0, Math.min(4, tag.getInt("Fase")));
		data.vigiasDerrotados = Math.max(0, tag.getInt("VigiasDerrotados"));
		data.perforaciones = Math.max(0, tag.getInt("Perforaciones"));
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		tag.putInt("Fase", fase);
		tag.putInt("VigiasDerrotados", vigiasDerrotados);
		tag.putInt("Perforaciones", perforaciones);
		return tag;
	}

	public int getFase() { return fase; }
	public int getVigiasDerrotados() { return vigiasDerrotados; }
	public int getPerforaciones() { return perforaciones; }

	public void registrarPerforacion() {
		perforaciones++;
		setDirty();
	}

	public void registrarVigiaDerrotado(ServerLevel level) {
		vigiasDerrotados++;
		avanzar(level, 3);
		setDirty();
	}

	/** Avanza la fase global y sincroniza a todos los jugadores conectados. */
	public boolean avanzar(ServerLevel level, int nuevaFase) {
		if (nuevaFase <= fase) return false;
		fase = Math.max(0, Math.min(4, nuevaFase));
		setDirty();
		sincronizar(level);
		return true;
	}

	public void sincronizar(ServerLevel level) {
		FaseMundoPayload payload = new FaseMundoPayload(fase, vigiasDerrotados);
		for (ServerPlayer player : level.players()) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	public void sincronizarCon(ServerPlayer player) {
		ServerPlayNetworking.send(player, new FaseMundoPayload(fase, vigiasDerrotados));
	}

	public static void alEntrar(ServerPlayer player) {
		get(player.serverLevel()).sincronizarCon(player);
	}

	/** Evalúa los umbrales de progreso y avanza la fase si procede. */
	public static void evaluar(ServerLevel level, int descubrimientos, boolean maquinaActiva, int nodosInvestigados) {
		FaseMundoData datos = get(level);
		int objetivo = 0;
		if (maquinaActiva || datos.perforaciones > 0) objetivo = 1;
		if (descubrimientos >= 2 || nodosInvestigados >= 2) objetivo = Math.max(objetivo, 2);
		if (descubrimientos >= 3 || nodosInvestigados >= 4 || datos.vigiasDerrotados > 0) objetivo = Math.max(objetivo, 3);
		datos.avanzar(level, objetivo);
	}

	public static List<String> pistas() {
		return List.of(
			"guia.bajolaaguja.pagina1",
			"guia.bajolaaguja.pagina2",
			"guia.bajolaaguja.pagina6",
			"guia.bajolaaguja.pagina8",
			"guia.bajolaaguja.pagina10"
		);
	}

}
