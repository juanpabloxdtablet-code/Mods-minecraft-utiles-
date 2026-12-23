package com.bajolaaguja.client.render;

import com.bajolaaguja.block.entity.NucleoAgujaBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.Blocks;

public class NucleoAgujaRenderer implements BlockEntityRenderer<NucleoAgujaBlockEntity> {
	public NucleoAgujaRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(NucleoAgujaBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
		// Renderizar una "aguja" simple que desciende según el progreso.
		// Placeholder visual (Fase 2): se sustituirá por modelo/animación GeckoLib en Fase 5.
		double progreso = be.getProgresoPerforacion() / 100.0;
		double profundidad = 0.2 + (progreso * 1.8); // baja hasta ~2 bloques
		if (be.getModo() == NucleoAgujaBlockEntity.Modo.APAGADA) {
			profundidad = 0.2;
		}

		poseStack.pushPose();
		// cuerpo de la aguja (barra)
		poseStack.translate(0.3125, -profundidad, 0.3125);
		poseStack.scale(0.375f, 1.2f, 0.375f);
		Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
			Blocks.CHAIN.defaultBlockState(), poseStack, buffer, light, overlay);
		poseStack.popPose();

		// punta
		poseStack.pushPose();
		poseStack.translate(0.35, -profundidad - 0.35, 0.35);
		poseStack.scale(0.3f, 0.3f, 0.3f);
		Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
			Blocks.POINTED_DRIPSTONE.defaultBlockState(), poseStack, buffer, light, overlay);
		poseStack.popPose();

		// indicador luminoso cuando escucha
		if (be.getModo() == NucleoAgujaBlockEntity.Modo.ESCUCHANDO || be.getModo() == NucleoAgujaBlockEntity.Modo.PERFORANDO) {
			poseStack.pushPose();
			poseStack.translate(0.25, 1.01, 0.25);
			poseStack.scale(0.5f, 0.1f, 0.5f);
			Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
				Blocks.SEA_LANTERN.defaultBlockState(), poseStack, buffer, light, overlay);
			poseStack.popPose();
		}
	}
}
