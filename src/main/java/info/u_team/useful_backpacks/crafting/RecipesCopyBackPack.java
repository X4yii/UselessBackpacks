package info.u_team.useful_backpacks.crafting;

import java.util.ArrayList;
import java.util.List;

import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.init.UsefulBackPacksItems;
import info.u_team.useful_backpacks.item.ItemBackPack;
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.CraftingHelper.ShapedPrimer;
import net.minecraftforge.oredict.OreDictionary;

public class RecipesCopyBackPack extends ShapedRecipes {

	public RecipesCopyBackPack(boolean large) {
		this(createPrimer(large), large);
	}

	private RecipesCopyBackPack(ShapedPrimer primer, boolean large) {
		super("", primer.width, primer.height, primer.input,
				new ItemStack(UsefulBackPacksItems.backpack, 1,
						large ? EnumBackPacks.LARGE.getMetadata() : EnumBackPacks.MEDIUM.getMetadata()));
	}

	private static ShapedPrimer createPrimer(boolean large) {
		final int inputMeta = large ? EnumBackPacks.MEDIUM.getMetadata() : EnumBackPacks.SMALL.getMetadata();
		return CraftingHelper.parseShaped(
				"WLW", "LBL", "WLW",
				'W', new ItemStack(Blocks.WOOL, 1, OreDictionary.WILDCARD_VALUE),
				'L', "leather",
				'B', new ItemStack(UsefulBackPacksItems.backpack, 1, inputMeta)
		);
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		final ItemStack backpack = getRecipeOutput().copy();
		Integer baseColor = null;
		final List<EnumDyeColor> woolColors = new ArrayList<>();
		final List<float[]> rgbComponents = new ArrayList<>();

		for (int k = 0; k < inv.getSizeInventory(); ++k) {
			final ItemStack slotStack = inv.getStackInSlot(k);
			if (slotStack.isEmpty()) {
				continue;
			}
			if (slotStack.getItem() instanceof ItemBackPack) {
				final NBTTagCompound compound = slotStack.getTagCompound();
				if (compound != null) {
					backpack.setTagCompound(compound.copy());
				}
				if (UsefulBackPacksItems.backpack.hasColor(slotStack)) {
					baseColor = UsefulBackPacksItems.backpack.getColor(slotStack);
				}
			} else {
				final EnumDyeColor color = BackpackColorUtil.detectWoolColor(slotStack);
				if (color != null) {
					woolColors.add(color);
					rgbComponents.add(color.getColorComponentValues());
				}
			}
		}

		if (!BackpackColorUtil.areAllWhite(woolColors)) {
			UsefulBackPacksItems.backpack.setColor(backpack, BackpackColorUtil.mixColors(baseColor, rgbComponents));
		}
		return backpack;
	}

}
