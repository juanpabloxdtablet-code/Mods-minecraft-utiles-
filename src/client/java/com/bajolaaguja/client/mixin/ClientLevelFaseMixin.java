package com.bajolaaguja.client.mixin;

import com.bajolaaguja.client.Config;
import com.bajolaaguja.client.FaseCliente;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tiñe el cielo según la fase global despertada por la Aguja. */
@Mixin(ClientLevel.class)
public class ClientLevelFaseMixin {
	@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
	private void bajolaaguja$cieloPorFase(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
		Config cfg = Config.get();
		if (FaseCliente.fase <= 0 || cfg.reducirEfectos || !cfg.cieloPorFase) return;
		Vec3 original = cir.getReturnValue();
		int color = FaseCliente.colorCielo();
		float r = ((color >> 16) & 0xFF) / 255.0f;
		float g = ((color >> 8) & 0xFF) / 255.0f;
		float b = (color & 0xFF) / 255.0f;
		float mezcla = Math.min(0.70f, 0.16f * FaseCliente.fase) * cfg.intensidad;
		cir.setReturnValue(new Vec3(
			original.x * (1.0f - mezcla) + r * mezcla,
			original.y * (1.0f - mezcla) + g * mezcla,
			original.z * (1.0f - mezcla) + b * mezcla));
	}
}
