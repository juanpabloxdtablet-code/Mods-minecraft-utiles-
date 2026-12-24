package com.bajolaaguja.item;

import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.progress.FaseMundoData;
import com.bajolaaguja.progress.ModAdvancements;
import com.bajolaaguja.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Sello del Abismo: sella la máquina completa y desencadena el desenlace de la historia. */
public class SelloDelAbismoItem extends Item {
	public SelloDelAbismoItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext contexto) {
		Level level = contexto.getLevel();
		BlockPos pos = contexto.getClickedPos();
		if (level.isClientSide) return InteractionResult.SUCCESS;
		if (!(level.getBlockEntity(pos) instanceof NucleoAgujaBlockEntity nucleo)
			|| !(level instanceof ServerLevel server)) {
			contexto.getPlayer().displayClientMessage(
				Component.translatable("message.bajolaaguja.sello.debe_ser_nucleo"), false);
			return InteractionResult.FAIL;
		}
		if (nucleo.etapa() < 3 || FaseMundoData.get(server).getVigiasDerrotados() < 1) {
			contexto.getPlayer().displayClientMessage(
				Component.translatable("message.bajolaaguja.sello.no_listo"), false);
			return InteractionResult.FAIL;
		}
		if (nucleo.activarSello()) {
			FaseMundoData.get(server).avanzar(server, 4);
			server.playSound(null, pos, ModSounds.NUCLEO_ACTIVAR, SoundSource.BLOCKS, 1.0f, 0.5f);
			server.sendParticles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM,
				pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
			for (int i = 0; i < 4; i++) {
				double ang = i * Math.PI / 2.0;
				server.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
					pos.getX() + 0.5 + Math.cos(ang) * 2.0, pos.getY() + 1.4,
					pos.getZ() + 0.5 + Math.sin(ang) * 2.0, 24, 0.4, 1.0, 0.4, 0.12);
			}
			server.playSound(null, pos, ModSounds.NUCLEO_PERFORAR, SoundSource.BLOCKS, 1.0f, 0.5f);
			if (contexto.getPlayer() instanceof net.minecraft.server.level.ServerPlayer sp) {
				ModAdvancements.finalAlcanzado(sp);
			}
			for (net.minecraft.server.level.ServerPlayer jugador : server.players()) {
				jugador.displayClientMessage(Component.translatable("message.bajolaaguja.sello.final"), false);
			}
			if (!contexto.getPlayer().getAbilities().instabuild) {
				contexto.getItemInHand().shrink(1);
			}
		}
		return InteractionResult.CONSUME;
	}
}
