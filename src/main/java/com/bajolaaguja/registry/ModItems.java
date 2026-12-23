package com.bajolaaguja.registry;

import com.bajolaaguja.BajoLaAguja;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.List;

public class ModItems {
	public static final ResourceKey<CreativeModeTab> GRUPO_BAJO_LA_AGUJA = ResourceKey.create(
		Registries.CREATIVE_MODE_TAB, BajoLaAguja.id("bajolaaguja"));

	public static final Item NUCLEO_AGUJA = register("nucleo_aguja",
		new BlockItem(ModBlocks.NUCLEO_AGUJA, new Item.Properties()));
	public static final Item BLOQUE_MAQUINA = register("bloque_maquina",
		new BlockItem(ModBlocks.BLOQUE_MAQUINA, new Item.Properties()));
	public static final Item CABEZA_PERFORACION = register("cabeza_perforacion",
		new BlockItem(ModBlocks.CABEZA_PERFORACION, new Item.Properties()));
	public static final Item BRAZO_AGUJA = register("brazo_aguja",
		new BlockItem(ModBlocks.BRAZO_AGUJA, new Item.Properties()));

	public static final Item VIGIA_AGUJA_SPAWN_EGG = register("vigia_aguja_spawn_egg",
		new net.minecraft.world.item.SpawnEggItem(ModEntities.VIGIA_AGUJA, 0x5a3a1e, 0x7fd7ff, new Item.Properties()));

	public static final Item FRAGMENTO_DESCONOCIDO = register("fragmento_desconocido",
		new Item(new Item.Properties().stacksTo(64)));

	public static final Item GUIA_AGUJA = register("guia_aguja",
		new Item(new Item.Properties().stacksTo(1)
			.component(DataComponents.WRITTEN_BOOK_CONTENT, crearGuia())));

	private static WrittenBookContent crearGuia() {
		List<Filterable<Component>> paginas = List.of(
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina1")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina2")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina3")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina4")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina5")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina6"))
		);
		return new WrittenBookContent(Filterable.passThrough("Bajo la Aguja"), "La Máquina", 0, paginas, true);
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, BajoLaAguja.id(name), item);
	}

	public static void register() {
		CreativeModeTab tab = FabricItemGroup.builder()
			.icon(() -> new ItemStack(NUCLEO_AGUJA))
			.title(Component.translatable("itemGroup.bajolaaguja"))
			.displayItems((params, output) -> {
				output.accept(NUCLEO_AGUJA);
				output.accept(BLOQUE_MAQUINA);
				output.accept(CABEZA_PERFORACION);
				output.accept(BRAZO_AGUJA);
				output.accept(GUIA_AGUJA);
				output.accept(VIGIA_AGUJA_SPAWN_EGG);
				output.accept(FRAGMENTO_DESCONOCIDO);
			})
			.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, GRUPO_BAJO_LA_AGUJA, tab);
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando items y pestaña creativa.");
	}
}
