package info.u_team.useful_backpacks.container;

import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.inventory.InventoryBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotBackpack extends Slot {

	public SlotBackpack(IInventory inventoryIn, int index, int xPosition, int yPosition) {
		super(inventoryIn, index, xPosition, yPosition);
	}

	@Override
	public boolean isItemValid(ItemStack stack) {
		if (!canInsertStack(stack)) {
			return false;
		}
		return super.isItemValid(stack);
	}

	public static boolean canInsertStack(ItemStack stack) {
		if (stack.isEmpty()) {
			return true;
		}
		if (UselessBackpacksConfig.isItemBlacklisted(stack)) {
			return false;
		}
		if (stack.getItem() instanceof ItemBackPack) {
			if (!UselessBackpacksConfig.common.allowStackingBackpacks) {
				return false;
			}
			if (UselessBackpacksConfig.common.maxNestingDepth > 0 && InventoryBackPack.getNestingDepth(stack) >= UselessBackpacksConfig.common.maxNestingDepth) {
				return false;
			}
		}
		return true;
	}

}
