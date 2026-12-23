package com.bajolaaguja.network;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S: el jugador pulsa "Investigar" en la GUI del Núcleo. */
public record InvestigarPayload(BlockPos pos) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<InvestigarPayload> TYPE =
		new CustomPacketPayload.Type<>(BajoLaAguja.id("investigar_nucleo"));
	public static final StreamCodec<FriendlyByteBuf, InvestigarPayload> CODEC =
		StreamCodec.composite(BlockPos.STREAM_CODEC, InvestigarPayload::pos, InvestigarPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
