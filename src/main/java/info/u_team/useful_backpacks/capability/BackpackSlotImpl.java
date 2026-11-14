package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;

public class BackpackSlotImpl implements IBackpackSlot {

	private ItemStack backpack = ItemStack.EMPTY;

	@Nonnull
	@Override
	public ItemStack getBackpack() {
		return backpack == null ? ItemStack.EMPTY : backpack;
	}

	@Override
	public void setBackpack(@Nonnull ItemStack stack) {
		this.backpack = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
	}

}
