package info.u_team.useful_backpacks.crafting;

import java.util.ArrayList;
import java.util.List;

import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.init.UsefulBackPacksItems;
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.CraftingHelper.ShapedPrimer;
import net.minecraftforge.oredict.OreDictionary;

public class RecipesSmallBackPack extends ShapedRecipes {

	public RecipesSmallBackPack() {
		this(createPrimer());
	}

	private RecipesSmallBackPack(ShapedPrimer primer) {
		super("", primer.width, primer.height, primer.input, new ItemStack(UsefulBackPacksItems.backpack, 1, EnumBackPacks.SMALL.getMetadata()));
	}

	private static ShapedPrimer createPrimer() {
		return CraftingHelper.parseShaped(
				"WLW", "LSL", "WLW",
				'W', new ItemStack(Blocks.WOOL, 1, OreDictionary.WILDCARD_VALUE),
				'L', "leather",
				'S', "string"
		);
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		final List<EnumDyeColor> woolColors = new ArrayList<>();
		final List<float[]> rgbComponents = new ArrayList<>();

		for (int k = 0; k < inv.getSizeInventory(); ++k) {
			final ItemStack slotStack = inv.getStackInSlot(k);
			final EnumDyeColor color = BackpackColorUtil.detectWoolColor(slotStack);
			if (color != null) {
				woolColors.add(color);
				rgbComponents.add(color.getColorComponentValues());
			}
		}

		final ItemStack backpack = getRecipeOutput().copy();
		if (!BackpackColorUtil.areAllWhite(woolColors)) {
			UsefulBackPacksItems.backpack.setColor(backpack, BackpackColorUtil.mixColors(null, rgbComponents));
		}
		return backpack;
	}

}
