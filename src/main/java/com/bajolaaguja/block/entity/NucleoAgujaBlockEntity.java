package com.bajolaaguja.block.entity;

import com.bajolaaguja.menu.NucleoAgujaMenu;
import com.bajolaaguja.registry.ModBlockEntities;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleTypes;
import org.jetbrains.annotations.Nullable;

public class NucleoAgujaBlockEntity extends BlockEntity implements MenuProvider {
	public enum Modo {
		APAGADA,
		ESCUCHANDO,
		PERFORANDO,
		AVERIADA;

		public Modo siguiente() {
			return switch (this) {
				case APAGADA -> ESCUCHANDO;
				case ESCUCHANDO -> PERFORANDO;
				case PERFORANDO -> APAGADA;
				case AVERIADA -> APAGADA;
			};
		}

		public String clave() {
			return name().toLowerCase();
		}
	}

	private Modo modo = Modo.APAGADA;
	private int energia = 0;
	private int progresoPerforacion = 0;
	public static final int ENERGIA_MAX = 100;
	public static final int COSTE_ESCUCHA = 1;
	public static final int COSTE_PERFORACION = 2;

	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> energia;
				case 1 -> progresoPerforacion;
				case 2 -> modo.ordinal();
				case 3 -> worldPosition.getX();
				case 4 -> worldPosition.getY();
				case 5 -> worldPosition.getZ();
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energia = value;
				case 1 -> progresoPerforacion = value;
				case 2 -> modo = Modo.values()[Math.max(0, Math.min(Modo.values().length - 1, value))];
				default -> { }
			}
		}

		@Override
		public int getCount() {
			return 6;
		}
	};

	public NucleoAgujaBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.NUCLEO_AGUJA, pos, state);
	}

	public static void tickServidor(Level level, BlockPos pos, BlockState state, NucleoAgujaBlockEntity be) {
		if (level.isClientSide) return;
		boolean dirty = false;

		// Recarga pasiva lenta (simula "energía ambiental" por ahora; Fase 2+ tendrá generación real)
		if (be.energia < ENERGIA_MAX && level.getGameTime() % 20 == 0) {
			be.energia = Math.min(ENERGIA_MAX, be.energia + 1);
			dirty = true;
		}

		switch (be.modo) {
			case ESCUCHANDO -> {
				if (level.getGameTime() % 40 == 0) {
					if (be.energia >= COSTE_ESCUCHA) {
						be.energia -= COSTE_ESCUCHA;
						emitirPulso((ServerLevel) level, pos, level.random);
						dirty = true;
					} else {
						be.modo = Modo.AVERIADA;
						level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.6f, 0.6f);
						dirty = true;
					}
				}
			}
			case PERFORANDO -> {
				if (level.getGameTime() % 20 == 0) {
					if (be.energia >= COSTE_PERFORACION) {
						be.energia -= COSTE_PERFORACION;
						be.progresoPerforacion++;
						emitirPerforacion((ServerLevel) level, pos, level.random);
						if (be.progresoPerforacion >= 100) {
							be.progresoPerforacion = 0;
							be.modo = Modo.ESCUCHANDO;
							level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 0.8f);
						}
						dirty = true;
					} else {
						be.modo = Modo.AVERIADA;
						be.progresoPerforacion = 0;
						level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.6f, 0.5f);
						dirty = true;
					}
				}
			}
			case AVERIADA, APAGADA -> {
			}
		}

		if (dirty) {
			be.setChanged();
		}
	}

	private static void emitirPulso(ServerLevel level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 1.1;
		double z = pos.getZ() + 0.5;
		level.sendParticles(ParticleTypes.SONIC_BOOM, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 6, 0.25, 0.1, 0.25, 0.02);
		level.playSound(null, pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.25f, 1.4f);
	}

	private static void emitirPerforacion(ServerLevel level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 0.2;
		double z = pos.getZ() + 0.5;
		level.sendParticles(ParticleTypes.SMOKE, x, y, z, 8, 0.2, 0.1, 0.2, 0.01);
		level.sendParticles(ParticleTypes.CRIT, x, y - 0.2, z, 4, 0.15, 0.1, 0.15, 0.02);
		level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.35f, 0.6f + random.nextFloat() * 0.2f);
	}

	public Modo alternarModo() {
		this.modo = this.modo.siguiente();
		if (this.modo == Modo.APAGADA) {
			this.progresoPerforacion = 0;
		}
		setChanged();
		return this.modo;
	}

	public Component resumenEstado() {
		String nombreModo = switch (this.modo) {
			case APAGADA -> "Apagada";
			case ESCUCHANDO -> "Escuchando";
			case PERFORANDO -> "Perforando";
			case AVERIADA -> "Averiada";
		};
		return Component.literal("§6[Núcleo de la Aguja] §7Modo: §f" + nombreModo
			+ " §7| Energía: §e" + energia + "§7/§e" + ENERGIA_MAX
			+ " §7| Progreso: §b" + progresoPerforacion + "%");
	}

	public Modo getModo() { return modo; }
	public int getEnergia() { return energia; }
	public int getProgresoPerforacion() { return progresoPerforacion; }
	public ContainerData getData() { return data; }

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putString("Modo", modo.name());
		tag.putInt("Energia", energia);
		tag.putInt("Progreso", progresoPerforacion);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		try {
			this.modo = Modo.valueOf(tag.getString("Modo"));
		} catch (IllegalArgumentException e) {
			this.modo = Modo.APAGADA;
		}
		this.energia = Math.max(0, Math.min(ENERGIA_MAX, tag.getInt("Energia")));
		this.progresoPerforacion = Math.max(0, tag.getInt("Progreso"));
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.bajolaaguja.nucleo_aguja");
	}

	@Override
	public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		return new NucleoAgujaMenu(containerId, inventory, this.data, ContainerLevelAccess.create(level, worldPosition), this.worldPosition);
	}
}
