package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;

public class BackpackSlotImpl implements IBackpackSlot {

	private ItemStack backpack = ItemStack.EMPTY;
	private String ownerProvider = DEFAULT_OWNER;

	@Nonnull
	@Override
	public ItemStack getBackpack() {
		return backpack == null ? ItemStack.EMPTY : backpack;
	}

	@Override
	public void setBackpack(@Nonnull ItemStack stack) {
		this.backpack = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
	}

	@Nonnull
	@Override
	public String getOwnerProvider() {
		return (ownerProvider == null || ownerProvider.isEmpty()) ? DEFAULT_OWNER : ownerProvider;
	}

	@Override
	public void setOwnerProvider(String ownerProvider) {
		this.ownerProvider = (ownerProvider == null || ownerProvider.isEmpty()) ? DEFAULT_OWNER : ownerProvider;
	}

}
