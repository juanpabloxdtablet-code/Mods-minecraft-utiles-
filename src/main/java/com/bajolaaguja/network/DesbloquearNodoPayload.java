package com.bajolaaguja.network;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S: desbloquea un nodo del árbol de investigación desde la GUI del núcleo. */
public record DesbloquearNodoPayload(BlockPos pos, int nodo) implements CustomPacketPayload {
	public static final Type<DesbloquearNodoPayload> TYPE =
		new Type<>(BajoLaAguja.id("desbloquear_nodo"));

	public static final StreamCodec<FriendlyByteBuf, DesbloquearNodoPayload> CODEC =
		StreamCodec.composite(
			BlockPos.STREAM_CODEC, DesbloquearNodoPayload::pos,
			ByteBufCodecs.VAR_INT, DesbloquearNodoPayload::nodo,
			DesbloquearNodoPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
