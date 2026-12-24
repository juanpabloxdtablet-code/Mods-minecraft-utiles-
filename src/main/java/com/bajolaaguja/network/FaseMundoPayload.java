package com.bajolaaguja.network;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** S2C: sincroniza la fase global del mundo y el número de Vigías vencidos. */
public record FaseMundoPayload(int fase, int vigiasDerrotados) implements CustomPacketPayload {
	public static final Type<FaseMundoPayload> TYPE =
		new Type<>(BajoLaAguja.id("fase_mundo"));

	public static final StreamCodec<FriendlyByteBuf, FaseMundoPayload> CODEC =
		StreamCodec.composite(
			ByteBufCodecs.VAR_INT, FaseMundoPayload::fase,
			ByteBufCodecs.VAR_INT, FaseMundoPayload::vigiasDerrotados,
			FaseMundoPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
