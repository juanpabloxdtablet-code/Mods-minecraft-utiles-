package com.bajolaaguja.block;

import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.bajolaaguja.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class NucleoAgujaBlock extends BaseEntityBlock {
	public static final MapCodec<NucleoAgujaBlock> CODEC = simpleCodec(NucleoAgujaBlock::new);

	public NucleoAgujaBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new NucleoAgujaBlockEntity(pos, state);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof NucleoAgujaBlockEntity nucleo) {
			if (player.isShiftKeyDown()) {
				// Shift: alternar modo (control rápido sin GUI)
				NucleoAgujaBlockEntity.Modo nuevo = nucleo.alternarModo();
				float pitch = switch (nuevo) {
					case APAGADA -> 0.7f;
					case ESCUCHANDO -> 1.2f;
					case PERFORANDO -> 0.9f;
					case AVERIADA -> 0.5f;
				};
				level.playSound(null, pos, com.bajolaaguja.registry.ModSounds.NUCLEO_ACTIVAR, SoundSource.BLOCKS, 0.6f, pitch);
				player.displayClientMessage(Component.translatable("message.bajolaaguja.nucleo.cambio",
					Component.translatable("mode.bajolaaguja." + nuevo.clave())), false);
				player.displayClientMessage(nucleo.resumenEstado(), false);
				return InteractionResult.CONSUME;
			}
			// Clic normal: abrir GUI
			player.openMenu(nucleo);
		}
		return InteractionResult.CONSUME;
	}

	private static String nombreModo(NucleoAgujaBlockEntity.Modo modo) {
		return switch (modo) {
			case APAGADA -> "Apagada";
			case ESCUCHANDO -> "Escuchando";
			case PERFORANDO -> "Perforando";
			case AVERIADA -> "Averiada";
		};
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide) return null;
		return createTickerHelper(type, ModBlockEntities.NUCLEO_AGUJA, NucleoAgujaBlockEntity::tickServidor);
	}
}
