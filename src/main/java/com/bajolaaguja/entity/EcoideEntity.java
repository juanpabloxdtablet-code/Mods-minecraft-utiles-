package com.bajolaaguja.entity;

import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.registry.ModBlocks;
import com.bajolaaguja.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;

/**
 * Ecoide: criatura de cristal y resonancia que acecha las fisuras.
 * Reacciona a los núcleos de la Aguja: se carga de energía, emite pulsos y se vuelve más veloz.
 */
public class EcoideEntity extends Monster {
	private int pulsoTimer = 60;
	private int cargaResonante = 0;

	public EcoideEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 18;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 44.0D)
			.add(Attributes.ATTACK_DAMAGE, 6.0D)
			.add(Attributes.MOVEMENT_SPEED, 0.30D)
			.add(Attributes.ARMOR, 3.0D)
			.add(Attributes.FOLLOW_RANGE, 20.0D);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.05D, false));
		this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 1.0D, 24.0f));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.75D));
		this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0f));
		this.goalSelector.addGoal(5, new ResonarConNucleoGoal());
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected SoundEvent getAmbientSound() { return ModSounds.NUCLEO_PULSO; }
	@Override
	protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.NUCLEO_AVERIA; }
	@Override
	protected SoundEvent getDeathSound() { return ModSounds.NUCLEO_AVERIA; }
	@Override
	protected float getSoundVolume() { return 0.35f; }

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide && this.level().getGameTime() % 20 == 0) {
			var attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
			if (attribute != null) {
				attribute.setBaseValue(0.30D + Math.min(0.25D, cargaResonante * 0.05D));
			}
		}
	}

	public int getCargaResonante() { return cargaResonante; }

	/** Objetivo propio: si hay un Núcleo cerca, resuena con él, se carga y libera partículas. */
	private class ResonarConNucleoGoal extends Goal {
		public ResonarConNucleoGoal() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

		@Override
		public boolean canUse() { return !level().isClientSide && pulsoTimer <= 0; }

		@Override
		public void start() {
			pulsoTimer = 90 + random.nextInt(60);
			boolean cerca = false;
			BlockPos centro = blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(
					centro.offset(-6, -4, -6), centro.offset(6, 4, 6))) {
				if (level().getBlockState(pos).is(ModBlocks.NUCLEO_AGUJA)) {
					cerca = true;
					break;
				}
			}
			if (cerca) {
				cargaResonante = Math.min(5, cargaResonante + 1);
				level().playSound(null, centro, ModSounds.NUCLEO_PULSO, SoundSource.HOSTILE, 0.55f, 1.4f);
				((net.minecraft.server.level.ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.0, getZ(),
					12, 0.5, 0.5, 0.5, 0.06);
			} else {
				cargaResonante = Math.max(0, cargaResonante - 1);
			}
		}
	}
}
