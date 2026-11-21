package info.u_team.useful_backpacks.container;

import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.compat.baubles.BaublesCompat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public enum BackpackSource {

	MAIN_HAND(0),
	OFF_HAND(1),
	INVENTORY(2),
	BAUBLE(3),
	DEDICATED_SLOT(4);

	private final int guiId;

	BackpackSource(int guiId) {
		this.guiId = guiId;
	}

	public int getGuiId() {
		return guiId;
	}

	public static BackpackSource byGuiId(int id) {
		for (final BackpackSource source : values()) {
			if (source.guiId == id) {
				return source;
			}
		}
		return null;
	}

	public ItemStack resolveStack(EntityPlayer player, int slotIndex) {
		if (player == null) {
			return ItemStack.EMPTY;
		}
		switch (this) {
		case MAIN_HAND:
			return player.getHeldItemMainhand();
		case OFF_HAND:
			return player.getHeldItemOffhand();
		case INVENTORY:
			if (slotIndex >= 0 && slotIndex < player.inventory.getSizeInventory()) {
				return player.inventory.getStackInSlot(slotIndex);
			}
			return ItemStack.EMPTY;
		case BAUBLE:
			return BaublesCompat.getBaubleStack(player, slotIndex);
		case DEDICATED_SLOT:
			return BackpackSlotHandler.getEquippedBackpack(player);
		default:
			return ItemStack.EMPTY;
		}
	}

}
