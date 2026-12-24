package com.bajolaaguja.item;

import com.bajolaaguja.entity.VigiaAgujaEntity;
import com.bajolaaguja.progress.FaseMundoData;
import com.bajolaaguja.registry.ModEntities;
import com.bajolaaguja.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Llave del Vigía: despierta al guardián de la fisura allí donde se usa. */
public class LlaveDelVigiaItem extends Item {
	public LlaveDelVigiaItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide) return InteractionResultHolder.success(stack);
		ServerLevel server = (ServerLevel) level;
		VigiaAgujaEntity jefe = new VigiaAgujaEntity(ModEntities.VIGIA_AGUJA, server);
		jefe.moveTo(player.getX() + player.getLookAngle().x * 5.0,
			player.getY(), player.getZ() + player.getLookAngle().z * 5.0,
			player.getYRot(), 0.0f);
		server.addFreshEntity(jefe);
		server.sendParticles(ParticleTypes.SONIC_BOOM, jefe.getX(), jefe.getY() + 1.0, jefe.getZ(),
			1, 0.0, 0.0, 0.0, 0.0);
		server.playSound(null, jefe.blockPosition(), ModSounds.NUCLEO_AVERIA, SoundSource.HOSTILE, 1.0f, 0.6f);
		FaseMundoData.get(server).avanzar(server, 3);
		player.displayClientMessage(Component.translatable("message.bajolaaguja.vigia.invocado"), false);
		if (!player.getAbilities().instabuild) stack.shrink(1);
		return InteractionResultHolder.consume(stack);
	}
}
