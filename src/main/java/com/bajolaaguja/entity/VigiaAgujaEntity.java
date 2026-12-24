package com.bajolaaguja.entity;

import com.bajolaaguja.progress.FaseMundoData;
import com.bajolaaguja.progress.ModAdvancements;
import com.bajolaaguja.registry.ModEntities;
import com.bajolaaguja.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Primer jefe: el Vigía de la Aguja.
 * Tres fases según su vida: embestida, pulso de resonancia e invocación de Ecoides.
 */
public class VigiaAgujaEntity extends Zombie {
	private final ServerBossEvent bossEvent = new ServerBossEvent(
		Component.translatable("entity.bajolaaguja.vigia_aguja"),
		BossEvent.BossBarColor.PURPLE,
		BossEvent.BossBarOverlay.PROGRESS);

	private int fase = 1;
	private int pulsoTimer = 120;
	private int invocacionTimer = 260;

	public VigiaAgujaEntity(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
		this.xpReward = 120;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 200.0D)
			.add(Attributes.ATTACK_DAMAGE, 12.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.25D)
			.add(Attributes.ARMOR, 8.0D)
			.add(Attributes.FOLLOW_RANGE, 32.0D);
	}

	public int getFase() { return fase; }

	@Override
	protected SoundEvent getAmbientSound() { return ModSounds.NUCLEO_PULSO; }
	@Override
	protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.NUCLEO_AVERIA; }
	@Override
	protected SoundEvent getDeathSound() { return ModSounds.NUCLEO_AVERIA; }
	@Override
	protected float getSoundVolume() { return 0.5f; }

	private void actualizarFase() {
		float vida = this.getHealth() / this.getMaxHealth();
		int nueva = vida > 0.66f ? 1 : (vida > 0.33f ? 2 : 3);
		if (nueva == fase) return;
		fase = nueva;
		bossEvent.setColor(switch (fase) {
			case 2 -> BossEvent.BossBarColor.RED;
			default -> BossEvent.BossBarColor.YELLOW;
		});
		AttributeInstance velocidad = this.getAttribute(Attributes.MOVEMENT_SPEED);
		if (velocidad != null) velocidad.setBaseValue(0.25D + (fase - 1) * 0.10D);
		if (this.level() instanceof ServerLevel server) {
			server.playSound(null, this.blockPosition(), ModSounds.NUCLEO_AVERIA,
				SoundSource.HOSTILE, 0.9f, 0.7f + fase * 0.15f);
			server.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1.2, this.getZ(),
				1, 0.0, 0.0, 0.0, 0.0);
			for (ServerPlayer jugador : server.getEntitiesOfClass(ServerPlayer.class,
					AABB.ofSize(this.position(), 40, 40, 40))) {
				jugador.displayClientMessage(Component.translatable(
					"message.bajolaaguja.vigia.fase", fase), false);
			}
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		actualizarFase();
		if (!(this.level() instanceof ServerLevel server)) return;

		if (--pulsoTimer <= 0) {
			pulsoTimer = Math.max(45, 130 - fase * 25);
			pulsoResonancia(server);
		}
		if (fase >= 2 && --invocacionTimer <= 0) {
			invocacionTimer = Math.max(140, 320 - fase * 60);
			invocarEcoides(server);
		}
	}

	/** Onda expansiva: daña y empuja a los jugadores cercanos, con partículas y sonido propios. */
	private void pulsoResonancia(ServerLevel server) {
		BlockPos pos = this.blockPosition();
		server.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.0, this.getZ(),
			18 + fase * 6, 1.2, 0.5, 1.2, 0.08);
		server.playSound(null, pos, ModSounds.NUCLEO_PULSO, SoundSource.HOSTILE, 0.8f, 0.6f + fase * 0.15f);
		for (ServerPlayer jugador : server.getEntitiesOfClass(ServerPlayer.class,
				AABB.ofSize(this.position(), 12 + fase * 2, 8, 12 + fase * 2))) {
			jugador.hurt(server.damageSources().magic(), 3.0f + fase);
			jugador.knockback(0.6f, jugador.getX() - this.getX(), jugador.getZ() - this.getZ());
		}
	}

	private void invocarEcoides(ServerLevel server) {
		int cantidad = fase >= 3 ? 3 : 2;
		for (int i = 0; i < cantidad; i++) {
			EcoideEntity ecoide = new EcoideEntity(ModEntities.ECOIDE, server);
			double angulo = this.random.nextDouble() * Math.PI * 2.0;
			ecoide.moveTo(this.getX() + Math.cos(angulo) * 3.0, this.getY(),
				this.getZ() + Math.sin(angulo) * 3.0, 0.0f, 0.0f);
			server.addFreshEntity(ecoide);
			server.sendParticles(ParticleTypes.ELECTRIC_SPARK, ecoide.getX(), ecoide.getY() + 1.0,
				ecoide.getZ(), 10, 0.4, 0.4, 0.4, 0.05);
		}
		server.playSound(null, this.blockPosition(), ModSounds.NUCLEO_ACTIVAR, SoundSource.HOSTILE, 0.6f, 0.7f);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level() instanceof ServerLevel server) {
			FaseMundoData.get(server).registrarVigiaDerrotado(server);
			server.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1.0, this.getZ(),
				1, 0.0, 0.0, 0.0, 0.0);
			if (source.getEntity() instanceof ServerPlayer jugador) {
				ModAdvancements.vigiaDerrotado(jugador);
			}
			for (ServerPlayer jugador : server.players()) {
				jugador.displayClientMessage(Component.translatable("message.bajolaaguja.vigia.derrotado"), false);
			}
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossEvent.removePlayer(player);
	}
}
