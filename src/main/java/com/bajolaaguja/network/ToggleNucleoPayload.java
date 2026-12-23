package com.bajolaaguja.network;

import com.bajolaaguja.BajoLaAguja;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleNucleoPayload(BlockPos pos) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ToggleNucleoPayload> TYPE =
		new CustomPacketPayload.Type<>(BajoLaAguja.id("toggle_nucleo"));
	public static final StreamCodec<FriendlyByteBuf, ToggleNucleoPayload> CODEC =
		StreamCodec.composite(BlockPos.STREAM_CODEC, ToggleNucleoPayload::pos, ToggleNucleoPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
