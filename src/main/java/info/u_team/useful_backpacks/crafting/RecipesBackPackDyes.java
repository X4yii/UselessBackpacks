package info.u_team.useful_backpacks.crafting;

import java.util.ArrayList;
import java.util.List;

import info.u_team.useful_backpacks.item.ItemBackPack;
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.oredict.DyeUtils;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class RecipesBackPackDyes extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

	@Override
	public boolean matches(InventoryCrafting inv, World worldIn) {
		ItemStack backpackStack = ItemStack.EMPTY;
		boolean hasDye = false;

		for (int i = 0; i < inv.getSizeInventory(); ++i) {
			final ItemStack slotStack = inv.getStackInSlot(i);
			if (slotStack.isEmpty()) {
				continue;
			}
			if (slotStack.getItem() instanceof ItemBackPack) {
				if (!backpackStack.isEmpty()) {
					return false;
				}
				backpackStack = slotStack;
			} else if (DyeUtils.isDye(slotStack)) {
				hasDye = true;
			} else {
				return false;
			}
		}

		return !backpackStack.isEmpty() && hasDye;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		ItemStack result = ItemStack.EMPTY;
		ItemBackPack backpackItem = null;
		Integer baseColor = null;
		final List<float[]> addedColors = new ArrayList<>();

		for (int k = 0; k < inv.getSizeInventory(); ++k) {
			final ItemStack slotStack = inv.getStackInSlot(k);
			if (slotStack.isEmpty()) {
				continue;
			}
			if (slotStack.getItem() instanceof ItemBackPack) {
				if (!result.isEmpty()) {
					return ItemStack.EMPTY;
				}
				backpackItem = (ItemBackPack) slotStack.getItem();
				result = slotStack.copy();
				result.setCount(1);
				if (backpackItem.hasColor(slotStack)) {
					baseColor = backpackItem.getColor(slotStack);
				}
			} else {
				final java.util.Optional<EnumDyeColor> optColor = DyeUtils.colorFromStack(slotStack);
				if (!optColor.isPresent()) {
					return ItemStack.EMPTY;
				}
				addedColors.add(optColor.get().getColorComponentValues());
			}
		}

		if (backpackItem == null || result.isEmpty() || addedColors.isEmpty()) {
			return ItemStack.EMPTY;
		}

		final int mixedColor = BackpackColorUtil.mixColors(baseColor, addedColors);
		backpackItem.setColor(result, mixedColor);
		return result;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return ItemStack.EMPTY;
	}

	@Override
	public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
		final NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
		for (int i = 0; i < remaining.size(); ++i) {
			remaining.set(i, ForgeHooks.getContainerItem(inv.getStackInSlot(i)));
		}
		return remaining;
	}

	@Override
	public boolean isDynamic() {
		return true;
	}

	@Override
	public boolean canFit(int width, int height) {
		return width * height >= 2;
	}

}
