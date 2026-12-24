package com.bajolaaguja.client.mixin;

import com.bajolaaguja.client.Config;
import com.bajolaaguja.client.FaseCliente;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tiñe la niebla ambiental según la fase global de la Aguja. */
@Mixin(FogRenderer.class)
public class FogRendererFaseMixin {
	@Shadow private static float fogRed;
	@Shadow private static float fogGreen;
	@Shadow private static float fogBlue;

	@Inject(method = "setupColor", at = @At("RETURN"))
	private static void bajolaaguja$nieblaPorFase(Camera camera, float partialTick, ClientLevel level,
												  int renderDistance, float skyDarken, CallbackInfo ci) {
		Config cfg = Config.get();
		if (FaseCliente.fase <= 0 || cfg.reducirEfectos || !cfg.nieblaPorFase) return;
		if (camera.getFluidInCamera() != FogType.NONE) return;
		int color = FaseCliente.colorNiebla();
		float r = ((color >> 16) & 0xFF) / 255.0f;
		float g = ((color >> 8) & 0xFF) / 255.0f;
		float b = (color & 0xFF) / 255.0f;
		float mezcla = Math.min(0.75f, 0.18f * FaseCliente.fase) * cfg.intensidad;
		fogRed = fogRed * (1.0f - mezcla) + r * mezcla;
		fogGreen = fogGreen * (1.0f - mezcla) + g * mezcla;
		fogBlue = fogBlue * (1.0f - mezcla) + b * mezcla;
		com.mojang.blaze3d.systems.RenderSystem.setShaderFogColor(fogRed, fogGreen, fogBlue);
	}
}
