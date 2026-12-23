package com.bajolaaguja.client.screen;

import com.bajolaaguja.menu.NucleoAgujaMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class NucleoAgujaScreen extends AbstractContainerScreen<NucleoAgujaMenu> {
	public NucleoAgujaScreen(NucleoAgujaMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 176;
		this.imageHeight = 120;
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
		int barY = y + 45;
		int barW = 136;
		int barH = 12;
		g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF5A3A1E);
		g.fill(barX, barY, barX + barW, barY + barH, 0xFF3A2A1E);
		int energia = menu.getEnergia();
		int fill = Math.max(0, Math.min(barW, (energia * barW) / 100));
		g.fill(barX, barY, barX + fill, barY + barH, 0xFF7FD7FF);

		// Barra progreso
		int pY = y + 78;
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

		String modo = switch (menu.getModo()) {
			case 0 -> "APAGADA";
			case 1 -> "ESCUCHANDO";
			case 2 -> "PERFORANDO";
			case 3 -> "AVERIADA";
			default -> "DESCONOCIDO";
		};
		int colorModo = switch (menu.getModo()) {
			case 1 -> 0xFF7FD7FF;
			case 2 -> 0xFFFFB34D;
			case 3 -> 0xFFFF6666;
			default -> 0xFFB0B0B0;
		};

		g.drawString(this.font, this.title, x + 12, y + 10, 0xFFE6C88A, false);
		g.drawString(this.font, "Modo: " + modo, x + 12, y + 28, colorModo, false);
		g.drawString(this.font, "Energía: " + menu.getEnergia() + "/100", x + 12, y + 48 - 12, 0xFFDDD2C0, false);
		g.drawString(this.font, "Progreso de perforación: " + menu.getProgreso() + "%", x + 12, y + 66, 0xFFDDD2C0, false);
		g.drawString(this.font, "Shift+clic en el bloque: cambiar modo", x + 12, y + 100, 0xFF9A8A78, false);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		// Evitar labels por defecto (ya dibujamos nosotros)
	}
}
