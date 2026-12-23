package com.bajolaaguja.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Primer jefe: el Vigía de la Aguja. Una criatura que la máquina despierta sin querer.
 * Usa la IA de zombi por ahora; su comportamiento propio llegará en la fase 4.
 */
public class VigiaAgujaEntity extends Zombie {
	private final ServerBossEvent bossEvent = new ServerBossEvent(
		Component.translatable("entity.bajolaaguja.vigia_aguja"),
		BossEvent.BossBarColor.PURPLE,
		BossEvent.BossBarOverlay.PROGRESS);

	public VigiaAgujaEntity(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
		this.xpReward = 50;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 200.0D)
			.add(Attributes.ATTACK_DAMAGE, 12.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.25D)
			.add(Attributes.ARMOR, 8.0D);
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}
}
