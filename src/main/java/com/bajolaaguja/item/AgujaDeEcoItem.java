package com.bajolaaguja.item;

import com.bajolaaguja.registry.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Herramienta de investigación forjada con muestras de la Aguja. */
public class AgujaDeEcoItem extends PickaxeItem {
	public static final Tier TIER = new Tier() {
		@Override public int getUses() { return 780; }
		@Override public float getSpeed() { return 9.0f; }
		@Override public float getAttackDamageBonus() { return 3.0f; }
		@Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_DIAMOND_TOOL; }
		@Override public int getEnchantmentValue() { return 12; }
		@Override public Ingredient getRepairIngredient() { return Ingredient.of(ModItems.ESENCIA_RESONANTE); }
	};

	public AgujaDeEcoItem(Properties properties) {
		super(TIER, properties);
	}

	@Override
	public boolean isEnchantable(ItemStack stack) {
		return true;
	}
}
