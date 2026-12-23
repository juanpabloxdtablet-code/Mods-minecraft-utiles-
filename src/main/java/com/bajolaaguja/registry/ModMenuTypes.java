package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import com.bajolaaguja.menu.NucleoAgujaMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
	public static final MenuType<NucleoAgujaMenu> NUCLEO_AGUJA =
		Registry.register(BuiltInRegistries.MENU, BajoLaAguja.id("nucleo_aguja"),
			new MenuType<>(NucleoAgujaMenu::new, FeatureFlags.VANILLA_SET));

	public static void register() {
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando menús.");
	}
}
