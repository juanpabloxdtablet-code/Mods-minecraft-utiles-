package com.bajolaaguja.menu;

import com.bajolaaguja.registry.ModBlocks;
import com.bajolaaguja.registry.ModMenuTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class NucleoAgujaMenu extends AbstractContainerMenu {
	private final ContainerData data;
	private final ContainerLevelAccess access;
	private final net.minecraft.core.BlockPos pos;

	public NucleoAgujaMenu(int containerId, Inventory playerInventory) {
		this(containerId, playerInventory, new SimpleContainerData(12), ContainerLevelAccess.NULL, net.minecraft.core.BlockPos.ZERO);
	}

	public NucleoAgujaMenu(int containerId, Inventory playerInventory, ContainerData data, ContainerLevelAccess access) {
		this(containerId, playerInventory, data, access, net.minecraft.core.BlockPos.ZERO);
	}

	public NucleoAgujaMenu(int containerId, Inventory playerInventory, ContainerData data, ContainerLevelAccess access, net.minecraft.core.BlockPos pos) {
		super(ModMenuTypes.NUCLEO_AGUJA, containerId);
		checkContainerDataCount(data, 12);
		this.data = data;
		this.access = access;
		this.pos = pos;
		addDataSlots(data);
	}

	public int getEnergia() { return data.get(0); }
	public int getProgreso() { return data.get(1); }
	public int getModo() { return data.get(2); }
	public int getEtapa() { return data.get(6); }
	public int getDescubrimientos() { return data.get(7); }
	public int getUltimoHallazgo() { return data.get(8); }
	public int getMascaraNodos() { return data.get(9); }
	public int getFaseMundo() { return data.get(10); }
	public boolean isSelloActivado() { return data.get(11) != 0; }
	public net.minecraft.core.BlockPos getPos() {
		if (pos.equals(net.minecraft.core.BlockPos.ZERO)) {
			return new net.minecraft.core.BlockPos(data.get(3), data.get(4), data.get(5));
		}
		return pos;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(access, player, ModBlocks.NUCLEO_AGUJA);
	}
}
