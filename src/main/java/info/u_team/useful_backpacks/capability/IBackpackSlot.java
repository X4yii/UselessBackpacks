package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;

public interface IBackpackSlot {

	String DEFAULT_OWNER = "baubles_legacy";

	@Nonnull
	ItemStack getBackpack();

	void setBackpack(@Nonnull ItemStack stack);

	@Nonnull
	String getOwnerProvider();

	void setOwnerProvider(String ownerProvider);

	default void copyFrom(IBackpackSlot other) {
		if (other == null) {
			setBackpack(ItemStack.EMPTY);
			setOwnerProvider(DEFAULT_OWNER);
		} else {
			setBackpack(other.getBackpack().copy());
			setOwnerProvider(other.getOwnerProvider());
		}
	}

}
