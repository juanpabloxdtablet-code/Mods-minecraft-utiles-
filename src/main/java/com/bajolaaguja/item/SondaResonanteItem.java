package com.bajolaaguja.item;

import com.bajolaaguja.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Sonda de resonancia: localiza la estructura de la Aguja más cercana. */
public class SondaResonanteItem extends Item {
	public SondaResonanteItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext contexto) {
		Level level = contexto.getLevel();
		if (level.isClientSide) return InteractionResult.SUCCESS;
		ServerLevel server = (ServerLevel) level;
		BlockPos origen = contexto.getClickedPos();
		net.minecraft.tags.TagKey<net.minecraft.world.level.levelgen.structure.Structure> tag =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
				com.bajolaaguja.BajoLaAguja.id("estructuras_aguja"));
		BlockPos hallazgo = server.findNearestMapStructure(tag, origen, 512, false);
		if (hallazgo != null) {
			contexto.getPlayer().displayClientMessage(
				Component.translatable("message.bajolaaguja.sonda.coordenadas",
					hallazgo.getX(), hallazgo.getY(), hallazgo.getZ()), false);
		} else {
			contexto.getPlayer().displayClientMessage(
				Component.translatable("message.bajolaaguja.sonda.sin_hallazgo"), false);
		}
		level.playSound(null, origen, ModSounds.NUCLEO_PULSO, SoundSource.PLAYERS, 0.6f, 1.7f);
		return InteractionResult.CONSUME;
	}
}
