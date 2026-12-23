package com.bajolaaguja.client.screen;

import com.bajolaaguja.menu.NucleoAgujaMenu;
import com.bajolaaguja.network.InvestigarPayload;
import com.bajolaaguja.network.ToggleNucleoPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class NucleoAgujaScreen extends AbstractContainerScreen<NucleoAgujaMenu> {
	private Button botonAlternar;

	public NucleoAgujaScreen(NucleoAgujaMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 176;
		this.imageHeight = 160;
	}

	@Override
	protected void init() {
		super.init();
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;
		this.botonAlternar = Button.builder(Component.translatable("screen.bajolaaguja.alternar"), btn -> {
			if (!this.menu.getPos().equals(net.minecraft.core.BlockPos.ZERO)) {
				ClientPlayNetworking.send(new ToggleNucleoPayload(this.menu.getPos()));
			}
		}).bounds(x + 20, y + 126, 64, 18).build();
		this.addRenderableWidget(this.botonAlternar);
		this.addRenderableWidget(Button.builder(Component.translatable("screen.bajolaaguja.investigar"), btn -> {
			if (!this.menu.getPos().equals(net.minecraft.core.BlockPos.ZERO)) {
				ClientPlayNetworking.send(new InvestigarPayload(this.menu.getPos()));
			}
		}).bounds(x + 92, y + 126, 64, 18).build());
	}

	@Override
	protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;
		// Fondo
		g.fill(x, y, x + imageWidth, y + imageHeight, 0xCC1A1410);
		g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF2B221A);
		// Marco
		g.fill(x, y, x + imageWidth, y + 2, 0xFFB87333);
		g.fill(x, y + imageHeight - 2, x + imageWidth, y + imageHeight, 0xFFB87333);
		g.fill(x, y, x + 2, y + imageHeight, 0xFFB87333);
		g.fill(x + imageWidth - 2, y, x + imageWidth, y + imageHeight, 0xFFB87333);

		// Barra energía
		int barX = x + 20;
		int barY = y + 48;
		int barW = 136;
		int barH = 12;
		g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF5A3A1E);
		g.fill(barX, barY, barX + barW, barY + barH, 0xFF3A2A1E);
		int energia = menu.getEnergia();
		int fill = Math.max(0, Math.min(barW, (energia * barW) / 100));
		g.fill(barX, barY, barX + fill, barY + barH, 0xFF7FD7FF);

		// Barra progreso
		int pY = y + 80;
		g.fill(barX - 1, pY - 1, barX + barW + 1, pY + barH + 1, 0xFF5A3A1E);
		g.fill(barX, pY, barX + barW, pY + barH, 0xFF3A2A1E);
		int prog = menu.getProgreso();
		int pfill = Math.max(0, Math.min(barW, (prog * barW) / 100));
		g.fill(barX, pY, barX + pfill, pY + barH, 0xFFFFB34D);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(g, mouseX, mouseY, partialTick);
		super.render(g, mouseX, mouseY, partialTick);
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;

		String claveModo = switch (menu.getModo()) {
			case 0 -> "apagada";
			case 1 -> "escuchando";
			case 2 -> "perforando";
			case 3 -> "averiada";
			default -> "apagada";
		};
		String modo = Component.translatable("mode.bajolaaguja." + claveModo).getString().toUpperCase();
		int colorModo = switch (menu.getModo()) {
			case 1 -> 0xFF7FD7FF;
			case 2 -> 0xFFFFB34D;
			case 3 -> 0xFFFF6666;
			default -> 0xFFB0B0B0;
		};

		g.drawString(this.font, this.title, x + 12, y + 10, 0xFFE6C88A, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.modo").getString() + ": " + modo, x + 12, y + 28, colorModo, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.energia").getString() + ": " + menu.getEnergia() + "/100", x + 12, y + 38, 0xFFDDD2C0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.progreso").getString() + ": " + menu.getProgreso() + "%", x + 12, y + 68, 0xFFDDD2C0, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.etapa").getString() + ": " + menu.getEtapa() + "/3", x + 12, y + 90, 0xFFE6C88A, false);
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.descubrimientos").getString() + ": " + menu.getDescubrimientos(), x + 12, y + 102, 0xFF9FD7B0, false);
		if (menu.getUltimoHallazgo() > 0) {
			g.drawString(this.font, Component.translatable("screen.bajolaaguja.ultimo").getString() + ": "
				+ Component.translatable("hallazgo.bajolaaguja." + menu.getUltimoHallazgo()).getString(), x + 12, y + 114, 0xFF9FD7B0, false);
		}
		g.drawString(this.font, Component.translatable("screen.bajolaaguja.ayuda").getString(), x + 12, y + 148, 0xFF9A8A78, false);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		// Evitar labels por defecto (ya dibujamos nosotros)
	}
}
