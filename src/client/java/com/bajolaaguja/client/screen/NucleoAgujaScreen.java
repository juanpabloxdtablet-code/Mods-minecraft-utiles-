package com.bajolaaguja.client.screen;

import com.bajolaaguja.menu.NucleoAgujaMenu;
import com.bajolaaguja.network.DesbloquearNodoPayload;
import com.bajolaaguja.network.InvestigarPayload;
import com.bajolaaguja.network.ToggleNucleoPayload;
import com.bajolaaguja.progress.Investigacion;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** GUI con pestañas: Estado, Mapa, Muestras y Árbol de investigación. */
public class NucleoAgujaScreen extends AbstractContainerScreen<NucleoAgujaMenu> {
	private int pestaña = 0;
	private Button[] botonesPestaña;

	public NucleoAgujaScreen(NucleoAgujaMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 240;
		this.imageHeight = 194;
	}

	private void cambiarPestaña(int nueva) {
		this.pestaña = nueva;
		reconstruirBotones();
	}

	@Override
	protected void init() {
		super.init();
		reconstruirBotones();
	}

	private void reconstruirBotones() {
		this.clearWidgets();
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;

		String[] pestañas = { "estado", "mapa", "muestras", "arbol" };
		botonesPestaña = new Button[4];
		for (int i = 0; i < 4; i++) {
			final int idx = i;
			botonesPestaña[i] = Button.builder(
					Component.translatable("screen.bajolaaguja.tab." + pestañas[i]),
					btn -> cambiarPestaña(idx))
				.bounds(x + 10 + i * 56, y + 8, 54, 16)
				.build();
			this.addRenderableWidget(botonesPestaña[i]);
		}

		// Acciones comunes abajo
		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.bajolaaguja.alternar"),
				btn -> enviar(new ToggleNucleoPayload(menu.getPos())))
			.bounds(x + 10, y + 164, 68, 18).build());
		this.addRenderableWidget(Button.builder(
				Component.translatable("screen.bajolaaguja.investigar"),
				btn -> enviar(new InvestigarPayload(menu.getPos())))
			.bounds(x + 84, y + 164, 68, 18).build());

		if (pestaña == 3) {
			int mask = menu.getMascaraNodos();
			int desc = menu.getDescubrimientos();
			int energia = menu.getEnergia();
			for (int idx = 0; idx < Investigacion.TOTAL; idx++) {
				final int i = idx;
				Investigacion nodo = Investigacion.values()[i];
				boolean desbloqueado = (mask & nodo.bit()) != 0;
				boolean disponible = !desbloqueado && desc >= nodo.muestraRequerida()
					&& energia >= nodo.costeEnergia();
				Button boton = Button.builder(
						Component.translatable(desbloqueado ? "screen.bajolaaguja.desbloqueado"
							: (disponible ? "screen.bajolaaguja.desbloquear" : "screen.bajolaaguja.bloqueado")),
						btn -> enviar(new DesbloquearNodoPayload(menu.getPos(), i)))
					.bounds(x + 174, y + 30 + i * 26, 56, 18)
					.build();
				boton.active = disponible;
				this.addRenderableWidget(boton);
			}
		}
	}

	private void enviar(Object payload) {
		if (menu.getPos().equals(net.minecraft.core.BlockPos.ZERO)) return;
		if (payload instanceof ToggleNucleoPayload p) ClientPlayNetworking.send(p);
		else if (payload instanceof InvestigarPayload p) ClientPlayNetworking.send(p);
		else if (payload instanceof DesbloquearNodoPayload p) ClientPlayNetworking.send(p);
	}

	@Override
	protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;
		g.fill(x, y, x + imageWidth, y + imageHeight, 0xCC1A1410);
		g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF2B221A);
		g.fill(x, y, x + imageWidth, y + 2, 0xFFB87333);
		g.fill(x, y + imageHeight - 2, x + imageWidth, y + imageHeight, 0xFFB87333);
		g.fill(x, y, x + 2, y + imageHeight, 0xFFB87333);
		g.fill(x + imageWidth - 2, y, x + imageWidth, y + imageHeight, 0xFFB87333);
		g.fill(x + 6, y + 26, x + imageWidth - 6, y + 27, 0xFF6A4A28);
		g.fill(x + 6, y + 158, x + imageWidth - 6, y + 159, 0xFF6A4A28);

		if (pestaña == 0) {
			int barX = x + 20, barW = 200, barH = 12;
			int energia = menu.getEnergia();
			g.fill(barX - 1, y + 48, barX + barW + 1, y + 48 + barH + 1, 0xFF5A3A1E);
			g.fill(barX, y + 48, barX + barW, y + 48 + barH, 0xFF3A2A1E);
			g.fill(barX, y + 48, barX + (energia * barW) / 100, y + 48 + barH, 0xFF7FD7FF);
			int pY = y + 84;
			g.fill(barX - 1, pY - 1, barX + barW + 1, pY + barH + 1, 0xFF5A3A1E);
			g.fill(barX, pY, barX + barW, pY + barH, 0xFF3A2A1E);
			g.fill(barX, pY, barX + (menu.getProgreso() * barW) / 100, pY + barH, 0xFFFFB34D);
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(g, mouseX, mouseY, partialTick);
		super.render(g, mouseX, mouseY, partialTick);
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;

		g.drawString(this.font, Component.translatable("screen.bajolaaguja.titulo"), x + 10, y + 28, 0xFFE6C88A, false);

		switch (pestaña) {
			case 0 -> renderEstado(g, x, y);
			case 1 -> renderMapa(g, x, y);
			case 2 -> renderMuestras(g, x, y);
			case 3 -> renderArbol(g, x, y);
		}
	}

	private String claveModo() {
		return switch (menu.getModo()) {
			case 0 -> "apagada";
			case 1 -> "escuchando";
			case 2 -> "perforando";
			case 3 -> "averiada";
			default -> "apagada";
		};
	}

	private void renderEstado(GuiGraphics g, int x, int y) {
		String modo = Component.translatable("mode.bajolaaguja." + claveModo()).getString().toUpperCase();
		int colorModo = switch (menu.getModo()) {
			case 1 -> 0xFF7FD7FF;
			case 2 -> 0xFFFFB34D;
			case 3 -> 0xFFFF6666;
			default -> 0xFFB0B0B0;
		};
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.modo").getString() + ": " + modo,
			x + 12, y + 38, colorModo, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.energia").getString()
			+ ": " + menu.getEnergia() + "/100", x + 12, y + 54, 0xFFDDD2C0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.progreso").getString()
			+ ": " + menu.getProgreso() + "%", x + 12, y + 74, 0xFFDDD2C0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.etapa").getString()
			+ ": " + menu.getEtapa() + "/3", x + 12, y + 100, 0xFFE6C88A, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.fase").getString()
			+ ": " + Component.translatable("fase.bajolaaguja." + menu.getFaseMundo()).getString(),
			x + 12, y + 114, 0xFF9FD7B0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.descubrimientos").getString()
			+ ": " + menu.getDescubrimientos() + "/3", x + 12, y + 128, 0xFF9FD7B0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.sello").getString()
			+ ": " + (menu.isSelloActivado()
				? Component.translatable("screen.bajolaaguja.si").getString()
				: Component.translatable("screen.bajolaaguja.no").getString()),
			x + 12, y + 142, 0xFFE6C88A, false);
		var pos = menu.getPos();
		g.drawString(this.font, "XYZ: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ(),
			x + 158, y + 142, 0xFF9A8A78, false);
	}

	private void renderMapa(GuiGraphics g, int x, int y) {
		int fase = menu.getFaseMundo();
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.fase").getString()
			+ ": " + Component.translatable("fase.bajolaaguja." + fase).getString(),
			x + 12, y + 42, 0xFFE6C88A, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.mapa_hint_" + Math.min(4, fase)),
			x + 12, y + 60, 0xFFDDD2C0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.mapa_biomas"),
			x + 12, y + 84, 0xFF9FD7B0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.mapa_sonda"),
			x + 12, y + 108, 0xFF9FD7B0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.mapa_vigia",
			menu.getFaseMundo() >= 3 ? "1" : "0"), x + 12, y + 132, 0xFFFFB34D, false);
	}

	private void renderMuestras(GuiGraphics g, int x, int y) {
		int desc = menu.getDescubrimientos();
		int ultimo = menu.getUltimoHallazgo();
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.descubrimientos").getString()
			+ ": " + desc + "/3", x + 12, y + 40, 0xFFE6C88A, false);
		for (int i = 1; i <= 3; i++) {
			boolean conocida = desc >= i;
			String texto = conocida
				? Component.translatable("hallazgo.bajolaaguja." + i).getString()
				: Component.translatable("screen.bajolaaguja.sin_descubrir").getString();
			g.drawString(this.font, (conocida ? "◆ " : "◇ ") + i + ". " + texto,
				x + 14, y + 58 + (i - 1) * 20, conocida ? 0xFF9FD7B0 : 0xFF7A6A5A, false);
		}
		if (ultimo > 0) {
			g.drawString(this.font, Component.translatable("screen.bajolaaguja.ultimo").getString()
				+ ": " + Component.translatable("hallazgo.bajolaaguja." + ultimo).getString(),
				x + 12, y + 130, 0xFF7FD7FF, false);
		}
	}

	private void renderArbol(GuiGraphics g, int x, int y) {
		int mask = menu.getMascaraNodos();
		int desc = menu.getDescubrimientos();
		int energia = menu.getEnergia();
		for (int i = 0; i < Investigacion.TOTAL; i++) {
			Investigacion nodo = Investigacion.values()[i];
			boolean desbloqueado = (mask & nodo.bit()) != 0;
			boolean disponible = !desbloqueado && desc >= nodo.muestraRequerida()
				&& energia >= nodo.costeEnergia();
			int yy = y + 34 + i * 26;
			g.drawString(this.font, (desbloqueado ? "◆ " : "◇ ")
					+ Component.translatable("nodo.bajolaaguja." + nodo.id()).getString(),
				x + 12, yy, desbloqueado ? 0xFF9FD7B0 : (disponible ? 0xFFE6C88A : 0xFF8A7A6A), false);
			g.drawString(this.font, Component.translatable("screen.bajolaaguja.nodo_req",
					nodo.muestraRequerida(), nodo.costeEnergia()).getString(),
				x + 12, yy + 10, 0xFF9A8A78, false);
		}
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		// Los textos se dibujan en render()
	}
}
