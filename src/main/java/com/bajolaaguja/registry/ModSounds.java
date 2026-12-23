package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
	public static final SoundEvent NUCLEO_ACTIVAR = register("nucleo_activar");
	public static final SoundEvent NUCLEO_PULSO = register("nucleo_pulso");
	public static final SoundEvent NUCLEO_PERFORAR = register("nucleo_perforar");
	public static final SoundEvent NUCLEO_AVERIA = register("nucleo_averia");

	private static SoundEvent register(String name) {
		var id = BajoLaAguja.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void register() {
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando sonidos.");
	}
}
