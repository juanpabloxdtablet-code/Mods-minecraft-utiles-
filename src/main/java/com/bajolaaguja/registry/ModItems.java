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
import net.minecraft.world.item.SpawnEggItem;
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

	public static final Item ECOIDE_SPAWN_EGG = register("ecoide_spawn_egg",
		new SpawnEggItem(ModEntities.ECOIDE, 0x346a78, 0x96f2ff, new Item.Properties()));

	public static final Item FRAGMENTO_DESCONOCIDO = register("fragmento_desconocido",
		new Item(new Item.Properties().stacksTo(64)));

	public static final Item ESENCIA_RESONANTE = register("esencia_resonante",
		new Item(new Item.Properties().stacksTo(64)));
	public static final Item POLVO_DE_AGUJA = register("polvo_de_aguja",
		new Item(new Item.Properties().stacksTo(64)));
	public static final Item NUCLEO_VIGIA = register("nucleo_vigia",
		new Item(new Item.Properties().stacksTo(16)));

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
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina6")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina7")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina8")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina9")),
			Filterable.passThrough(Component.translatable("guia.bajolaaguja.pagina10"))
		);
		return new WrittenBookContent(Filterable.passThrough("Bajo la Aguja"), "La Máquina", 0, paginas, true);
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, BajoLaAguja.id(name), item);
	}

	public static final Item MINERAL_RESONANTE = register("mineral_resonante",
		new BlockItem(ModBlocks.MINERAL_RESONANTE, new Item.Properties()));
	public static final Item PIEDRA_FISURA = register("piedra_fisura",
		new BlockItem(ModBlocks.PIEDRA_FISURA, new Item.Properties()));
	public static final Item TIERRA_ECO = register("tierra_eco",
		new BlockItem(ModBlocks.TIERRA_ECO, new Item.Properties()));
	public static final Item CRISTAL_AGUJA = register("cristal_aguja",
		new BlockItem(ModBlocks.CRISTAL_AGUJA, new Item.Properties()));
	public static final Item BRAZERO_ECO = register("brazero_eco",
		new BlockItem(ModBlocks.BRAZERO_ECO, new Item.Properties()));
	public static final Item ROCA_VIGIA = register("roca_vigia",
		new BlockItem(ModBlocks.ROCA_VIGIA, new Item.Properties()));
	public static final Item ENGRANAJE_AGUJA = register("engranaje_aguja",
		new BlockItem(ModBlocks.ENGRANAJE_AGUJA, new Item.Properties()));
	public static final Item AMPLIFICADOR_ECO = register("amplificador_eco",
		new BlockItem(ModBlocks.AMPLIFICADOR_ECO, new Item.Properties()));

	// Objetos desbloqueables mediante el árbol de investigación
	public static final Item AGUJA_DE_ECO = register("aguja_de_eco",
		new com.bajolaaguja.item.AgujaDeEcoItem(new Item.Properties().durability(780)));
	public static final Item SONDA_RESONANTE = register("sonda_resonante",
		new com.bajolaaguja.item.SondaResonanteItem(new Item.Properties().stacksTo(1).durability(32)));
	public static final Item LLAVE_DEL_VIGIA = register("llave_del_vigia",
		new com.bajolaaguja.item.LlaveDelVigiaItem(new Item.Properties().stacksTo(4)));
	public static final Item SELLO_DEL_ABISMO = register("sello_del_abismo",
		new com.bajolaaguja.item.SelloDelAbismoItem(new Item.Properties().stacksTo(1)));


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
				output.accept(ECOIDE_SPAWN_EGG);
				output.accept(MINERAL_RESONANTE);
				output.accept(PIEDRA_FISURA);
				output.accept(TIERRA_ECO);
				output.accept(CRISTAL_AGUJA);
				output.accept(BRAZERO_ECO);
				output.accept(ROCA_VIGIA);
				output.accept(ENGRANAJE_AGUJA);
				output.accept(ESENCIA_RESONANTE);
				output.accept(POLVO_DE_AGUJA);
				output.accept(NUCLEO_VIGIA);
				output.accept(AMPLIFICADOR_ECO);
				output.accept(AGUJA_DE_ECO);
				output.accept(SONDA_RESONANTE);
				output.accept(LLAVE_DEL_VIGIA);
				output.accept(SELLO_DEL_ABISMO);
				output.accept(FRAGMENTO_DESCONOCIDO);
			})
			.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, GRUPO_BAJO_LA_AGUJA, tab);
		BajoLaAguja.LOGGER.info("[Bajo la Aguja] Registrando items y pestaña creativa.");
	}
}
