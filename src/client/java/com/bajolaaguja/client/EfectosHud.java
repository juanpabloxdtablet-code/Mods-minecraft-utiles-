package com.bajolaaguja.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameType;

/** Efectos de pantalla y ambiente de la Aguja, respetando las opciones de reducción. */
public final class EfectosHud {
	private static int faseAnterior = 0;
	private static int avisoTicks = 0;
	private static final RandomSource AZAR = RandomSource.create();

	private EfectosHud() { }

	public static void registrar() {
		HudRenderCallback.EVENT.register(EfectosHud::dibujar);
		ClientTickEvents.END_CLIENT_TICK.register(EfectosHud::tick);
	}

	private static void tick(Minecraft client) {
		if (FaseCliente.fase != faseAnterior) {
			faseAnterior = FaseCliente.fase;
			avisoTicks = 140;
		}
		if (avisoTicks > 0) avisoTicks--;

		Config cfg = Config.get();
		if (client.level == null || client.player == null) return;
		if (cfg.reducirEfectos || !cfg.particulasAmbiente || FaseCliente.fase < 2) return;
		if (client.level.getGameTime() % 30 != 0) return;

		var player = client.player;
		int count = FaseCliente.fase >= 3 ? 3 : 1;
		for (int i = 0; i < count; i++) {
			double x = player.getX() + (AZAR.nextDouble() - 0.5) * 16.0;
			double y = player.getY() + AZAR.nextDouble() * 5.0 - 1.0;
			double z = player.getZ() + (AZAR.nextDouble() - 0.5) * 16.0;
			client.level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0, 0.05, 0.0);
		}
	}

	private static void dibujar(GuiGraphics g, net.minecraft.client.DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		Config cfg = Config.get();
		if (client.level == null || client.player == null) return;
		if (client.options.hideGui || (client.gameMode != null
			&& client.gameMode.getPlayerMode() == GameType.SPECTATOR)) return;
		if (cfg.reducirEfectos || FaseCliente.fase <= 0) return;

		int w = g.guiWidth();
		int h = g.guiHeight();
		if (cfg.overlayNarrativo) {
			// Viñeta sutil de resonancia en las esquinas (sin shaders, 8 rectángulos)
			int borde = Math.min(28, 8 + FaseCliente.fase * 4);
			int color = (FaseCliente.fase >= 3 ? 0x33184466 : 0x2210528A);
			g.fill(0, 0, borde, 2, color);
			g.fill(0, 0, 2, borde, color);
			g.fill(w - borde, 0, w, 2, color);
			g.fill(w - 2, 0, w, borde, color);
			g.fill(0, h - 2, borde, h, color);
			g.fill(0, h - borde, 2, h, color);
			g.fill(w - borde, h - 2, w, h, color);
			g.fill(w - 2, h - borde, w, h, color);
		}
		if (avisoTicks > 0) {
			String titulo = Component.translatable("fase.bajolaaguja." + FaseCliente.fase).getString();
			int alpha = Math.min(255, avisoTicks * 3) << 24;
			g.drawCenteredString(client.font, titulo, w / 2, 28, alpha | 0xE6C88A);
			if (FaseCliente.fase == 4) {
				String cierre = Component.translatable("message.bajolaaguja.sello.final").getString();
				g.drawCenteredString(client.font, cierre, w / 2, 46, alpha | 0xD8D0F0);
			}
		}
	}
}
