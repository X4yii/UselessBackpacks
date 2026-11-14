package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;

import net.minecraft.item.ItemStack;

public interface IBackpackSlot {

	@Nonnull
	ItemStack getBackpack();

	void setBackpack(@Nonnull ItemStack stack);

	default void copyFrom(IBackpackSlot other) {
		if (other == null) {
			setBackpack(ItemStack.EMPTY);
		} else {
			setBackpack(other.getBackpack().copy());
		}
	}

}
