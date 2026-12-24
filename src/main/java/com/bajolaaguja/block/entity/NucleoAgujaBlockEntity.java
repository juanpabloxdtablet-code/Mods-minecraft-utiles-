package com.bajolaaguja.block.entity;

import com.bajolaaguja.menu.NucleoAgujaMenu;
import com.bajolaaguja.progress.FaseMundoData;
import com.bajolaaguja.progress.Investigacion;
import com.bajolaaguja.registry.ModBlockEntities;
import com.bajolaaguja.registry.ModSounds;
import com.bajolaaguja.menu.NucleoAgujaMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import org.jetbrains.annotations.Nullable;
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
	/** Archivo de descubrimientos de la máquina (Fase 3): máscara de bits de muestras descubiertas. */
	public static final int TOTAL_HALLAZGOS = 3;
	private int mascaraHallazgos = 0;
	private int ultimoHallazgo = 0;
	/** Máscara de bits de nodos del árbol de investigación desbloqueados en este núcleo. */
	private int mascaraNodos = 0;
	private boolean selloActivado = false;
	public static final int ENERGIA_MAX = 100;
	public static final int COSTE_ESCUCHA = 1;
	public static final int COSTE_PERFORACION = 2;
	public static final int COSTE_INVESTIGAR = 20;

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
				case 6 -> etapa();
				case 7 -> Integer.bitCount(mascaraHallazgos);
				case 8 -> ultimoHallazgo;
				case 9 -> mascaraNodos;
				case 10 -> NucleoAgujaBlockEntity.this.level instanceof ServerLevel sl
					? FaseMundoData.get(sl).getFase() : 0;
				case 11 -> selloActivado ? 1 : 0;
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> energia = value;
				case 1 -> progresoPerforacion = value;
				case 2 -> modo = Modo.values()[Math.max(0, Math.min(Modo.values().length - 1, value))];
				case 9 -> mascaraNodos = value;
				case 11 -> selloActivado = value != 0;
				default -> { }
			}
		}

		@Override
		public int getCount() {
			return 12;
		}
	};


	public NucleoAgujaBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.NUCLEO_AGUJA, pos, state);
	}

	public static void tickServidor(Level level, BlockPos pos, BlockState state, NucleoAgujaBlockEntity be) {
		if (level.isClientSide) return;
		boolean dirty = false;

		// Recarga pasiva de energía ambiental: mejora con la etapa del multibloque
		// y se duplica si hay un Amplificador de Eco cerca.
		if (be.energia < ENERGIA_MAX && level.getGameTime() % 20 == 0) {
			int recarga = Math.max(1, be.etapa()) * (be.tieneAmplificadorCerca() ? 2 : 1);
			be.energia = Math.min(ENERGIA_MAX, be.energia + recarga);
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
						level.playSound(null, pos, ModSounds.NUCLEO_AVERIA, SoundSource.BLOCKS, 0.7f, 0.8f);
						dirty = true;
					}
				}
			}
			case PERFORANDO -> {
				if (!level.getBlockState(pos.below()).is(com.bajolaaguja.registry.ModBlocks.CABEZA_PERFORACION)) {
					be.modo = Modo.AVERIADA;
					be.progresoPerforacion = 0;
					level.playSound(null, pos, ModSounds.NUCLEO_AVERIA, SoundSource.BLOCKS, 0.7f, 0.6f);
					dirty = true;
					break;
				}
				if (level.getGameTime() % 20 == 0) {
					if (be.energia >= COSTE_PERFORACION) {
						be.energia -= COSTE_PERFORACION;
						be.progresoPerforacion += Math.max(1, be.etapa());
						emitirPerforacion((ServerLevel) level, pos, level.random);
						if (be.progresoPerforacion >= 100) {
							be.progresoPerforacion = 0;
							be.modo = Modo.ESCUCHANDO;
							be.anotarHallazgo();
							FaseMundoData.get((ServerLevel) level).registrarPerforacion();
							FaseMundoData.evaluar((ServerLevel) level, be.getDescubrimientos(), true,
								Integer.bitCount(be.mascaraNodos));
							level.playSound(null, pos, ModSounds.NUCLEO_ACTIVAR, SoundSource.BLOCKS, 0.8f, 1.2f);
							// La perforación completa expulsa un Fragmento Desconocido (material para recargar/investigar)
							net.minecraft.world.entity.item.ItemEntity hallazgo = new net.minecraft.world.entity.item.ItemEntity(
								level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
								new net.minecraft.world.item.ItemStack(com.bajolaaguja.registry.ModItems.FRAGMENTO_DESCONOCIDO));
							hallazgo.setDefaultPickUpDelay();
							level.addFreshEntity(hallazgo);
						}
						dirty = true;
					} else {
						be.modo = Modo.AVERIADA;
						be.progresoPerforacion = 0;
						level.playSound(null, pos, ModSounds.NUCLEO_AVERIA, SoundSource.BLOCKS, 0.7f, 0.6f);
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
		level.playSound(null, pos, ModSounds.NUCLEO_PULSO, SoundSource.BLOCKS, 0.35f, 1.1f);
	}

	private static void emitirPerforacion(ServerLevel level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 0.2;
		double z = pos.getZ() + 0.5;
		level.sendParticles(ParticleTypes.SMOKE, x, y, z, 8, 0.2, 0.1, 0.2, 0.01);
		level.sendParticles(ParticleTypes.CRIT, x, y - 0.2, z, 4, 0.15, 0.1, 0.15, 0.02);
		level.playSound(null, pos, ModSounds.NUCLEO_PERFORAR, SoundSource.BLOCKS, 0.35f, 0.8f + random.nextFloat() * 0.2f);
	}

	public Modo alternarModo() {
		Modo siguiente = this.modo.siguiente();
		// Requiere cabeza de perforación debajo para entrar en modo PERFORANDO (multibloque mínimo)
		if (siguiente == Modo.PERFORANDO && !tieneCabezaDebajo()) {
			this.modo = Modo.APAGADA;
			this.progresoPerforacion = 0;
			setChanged();
			return this.modo;
		}
		this.modo = siguiente;
		if (this.modo == Modo.APAGADA) {
			this.progresoPerforacion = 0;
		}
		setChanged();
		return this.modo;
	}

	private boolean tieneCabezaDebajo() {
		if (this.level == null) return false;
		return this.level.getBlockState(this.worldPosition.below()).is(com.bajolaaguja.registry.ModBlocks.CABEZA_PERFORACION);
	}

	/**
	 * Etapa de construcción del multibloque:
	 * 0 = sin Cabeza de Perforación, 1 = cabeza colocada, 2 = cabeza + al menos 2 Bloque de Máquina alrededor,
	 * 3 = etapa 2 + al menos un Brazo de la Aguja junto al núcleo.
	 */
	public int etapa() {
		if (this.level == null) return 0;
		BlockPos abajo = this.worldPosition.below();
		if (!this.level.getBlockState(abajo).is(com.bajolaaguja.registry.ModBlocks.CABEZA_PERFORACION)) return 0;
		int revestimientos = 0;
		for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			if (this.level.getBlockState(abajo.relative(d)).is(com.bajolaaguja.registry.ModBlocks.BLOQUE_MAQUINA)) {
				revestimientos++;
			}
		}
		if (revestimientos < 2) return 1;
		for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			if (this.level.getBlockState(this.worldPosition.relative(d)).is(com.bajolaaguja.registry.ModBlocks.BRAZO_AGUJA)) {
				return 3;
			}
		}
		return 2;
	}

	/** Un Amplificador de Eco a <=4 bloques duplica la recarga pasiva. */
	public boolean tieneAmplificadorCerca() {
		if (this.level == null) return false;
		net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();
		for (int dx = -4; dx <= 4; dx++) {
			for (int dy = -2; dy <= 2; dy++) {
				for (int dz = -4; dz <= 4; dz++) {
					if (this.level.getBlockState(
						p.set(this.worldPosition.getX() + dx, this.worldPosition.getY() + dy,
							this.worldPosition.getZ() + dz))
						.is(com.bajolaaguja.registry.ModBlocks.AMPLIFICADOR_ECO)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/** Desbloquea un nodo de investigación si cumple muestras y energía. 0 = no se pudo, 1..N = ordinal+1. */
	public int desbloquearNodo(Investigacion nodo, @Nullable ServerPlayer jugador) {
		if (Investigacion.estaDesbloqueado(mascaraNodos, nodo)) return 0;
		if (getDescubrimientos() < nodo.muestraRequerida()) return 0;
		if (energia < nodo.costeEnergia()) return 0;
		energia -= nodo.costeEnergia();
		mascaraNodos |= nodo.bit();
		setChanged();
		if (jugador != null) {
			nodo.otorgarRecetas(jugador);
		}
		return nodo.ordinal() + 1;
	}

	/** Activa el sello del abismo: desencadena el final de la historia. */
	public boolean activarSello() {
		if (selloActivado || etapa() < 3) return false;
		selloActivado = true;
		setChanged();
		return true;
	}

	public boolean isSelloActivado() { return selloActivado; }
	public int getMascaraNodos() { return mascaraNodos; }
	public boolean tieneNodo(Investigacion nodo) { return Investigacion.estaDesbloqueado(mascaraNodos, nodo); }

	/** Añade energía hasta el máximo. Devuelve cuánta se ha ganado realmente. */
	public int recargar(int cantidad) {
		int antes = this.energia;
		this.energia = Math.max(0, Math.min(ENERGIA_MAX, this.energia + cantidad));
		setChanged();
		return this.energia - antes;
	}

	/** Repara una máquina averiada. Devuelve false si no estaba averiada. */
	public boolean reparar() {
		if (this.modo != Modo.AVERIADA) {
			return false;
		}
		this.modo = Modo.APAGADA;
		this.progresoPerforacion = 0;
		this.energia = Math.min(ENERGIA_MAX, this.energia + 40);
		setChanged();
		return true;
	}

	public Component resumenEstado() {
		return Component.translatable("message.bajolaaguja.nucleo.estado",
			Component.translatable("mode.bajolaaguja." + this.modo.clave()),
			energia, ENERGIA_MAX, progresoPerforacion);
	}

	public Modo getModo() { return modo; }
	public int getEnergia() { return energia; }
	public int getProgresoPerforacion() { return progresoPerforacion; }
	public int getDescubrimientos() { return Integer.bitCount(mascaraHallazgos); }
	public int getMascaraHallazgos() { return mascaraHallazgos; }

	/** Anota la siguiente muestra no descubierta (sin repetir). Devuelve el índice 1..N o 0 si ya están todas. */
	private int anotarHallazgo() {
		for (int i = 0; i < TOTAL_HALLAZGOS; i++) {
			if ((mascaraHallazgos & (1 << i)) == 0) {
				mascaraHallazgos |= 1 << i;
				ultimoHallazgo = i + 1;
				return ultimoHallazgo;
			}
		}
		ultimoHallazgo = 0;
		return 0;
	}
	public int getUltimoHallazgo() { return ultimoHallazgo; }
	public ContainerData getData() { return data; }

	/** Gasta energía para descubrir la siguiente muestra. Devuelve la muestra 1..N, o 0 si no puede. */
	public int investigar() {
		if (this.energia < COSTE_INVESTIGAR) return 0;
		int hallazgo = anotarHallazgo();
		if (hallazgo == 0) return 0;
		this.energia -= COSTE_INVESTIGAR;
		setChanged();
		return hallazgo;
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.bajolaaguja.nucleo_aguja");
	}

	@Override
	public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		return new NucleoAgujaMenu(containerId, inventory, this.data, ContainerLevelAccess.create(level, worldPosition), this.worldPosition);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putString("Modo", modo.name());
		tag.putInt("Energia", energia);
		tag.putInt("Progreso", progresoPerforacion);
		tag.putInt("MascaraHallazgos", mascaraHallazgos);
		tag.putInt("UltimoHallazgo", ultimoHallazgo);
		tag.putInt("MascaraNodos", mascaraNodos);
		tag.putBoolean("SelloActivado", selloActivado);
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
		this.mascaraHallazgos = tag.getInt("MascaraHallazgos") & ((1 << TOTAL_HALLAZGOS) - 1);
		this.ultimoHallazgo = Math.max(0, tag.getInt("UltimoHallazgo"));
		this.mascaraNodos = tag.getInt("MascaraNodos") & ((1 << Investigacion.TOTAL) - 1);
		this.selloActivado = tag.getBoolean("SelloActivado");
	}

}