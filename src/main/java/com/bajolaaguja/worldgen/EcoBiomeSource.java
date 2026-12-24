package com.bajolaaguja.worldgen;

import com.bajolaaguja.BajoLaAguja;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;

import java.util.ArrayList;
import java.util.List;

/**
 * Fuente de biomas del Overworld: conserva TODOS los biomas vanilla del preset
 * y añade los dos biomas propios de Bajo la Aguja en nichos climáticos raros.
 */
public class EcoBiomeSource extends BiomeSource {
	public static final MapCodec<EcoBiomeSource> CODEC = RecordCodecBuilder.mapCodec(inst ->
		inst.group(RegistryOps.retrieveGetter(Registries.BIOME))
			.apply(inst, EcoBiomeSource::new));

	private final MultiNoiseBiomeSource delegate;

	public EcoBiomeSource(HolderGetter<Biome> getter) {
		var preset = MultiNoiseBiomeSourceParameterList.knownPresets()
			.get(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD);
		List<Pair<Climate.ParameterPoint, Holder<Biome>>> puntos = new ArrayList<>();
		for (var par : preset.values()) {
			Holder<Biome> holder = getter.getOrThrow(par.getSecond());
			puntos.add(new Pair<>(par.getFirst(), holder));
		}
		// Nuestros biomas: nichos de rareza alta para no desplazar a los vanilla
		puntos.add(new Pair<>(Climate.parameters(0.25f, 0.30f, 0.40f, -0.05f, 0.0f, 0.80f, 0.0f),
			getter.getOrThrow(ResourceKey.create(Registries.BIOME, BajoLaAguja.id("fisura_resonante")))));
		puntos.add(new Pair<>(Climate.parameters(0.75f, 0.70f, 0.42f, -0.10f, 0.0f, -0.80f, 0.0f),
			getter.getOrThrow(ResourceKey.create(Registries.BIOME, BajoLaAguja.id("erosion_abisal")))));
		this.delegate = MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(puntos));
	}

	public static void register() {
		Registry.register(BuiltInRegistries.BIOME_SOURCE, BajoLaAguja.id("overworld_con_eco"), CODEC);
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando fuente de biomas propia.");
	}

	@Override
	protected MapCodec<? extends BiomeSource> codec() {
		return CODEC;
	}

	@Override
	protected java.util.stream.Stream<Holder<Biome>> collectPossibleBiomes() {
		return delegate.possibleBiomes().stream();
	}

	@Override
	public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
		return delegate.getNoiseBiome(x, y, z, sampler);
	}
}
