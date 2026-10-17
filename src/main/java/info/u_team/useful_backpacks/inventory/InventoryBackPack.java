package info.u_team.useful_backpacks.inventory;

import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.util.Constants;

public class InventoryBackPack extends InventoryBasic {

	private final boolean client;
	private final ItemStack stack;
	private boolean dirty;
	private boolean loading;

	public InventoryBackPack(boolean client, ItemStack stack, int backpacksize) {
		super("backpack", false, backpacksize);
		this.client = client;
		this.stack = stack;
		readItemStack();
	}

	public ItemStack getStack() {
		return stack;
	}

	public boolean isDirty() {
		return dirty;
	}

	@Override
	public void markDirty() {
		super.markDirty();
		if (!loading) {
			dirty = true;
		}
	}

	public void saveIfDirty() {
		if (dirty) {
			writeItemStack();
			dirty = false;
		}
	}

	public void readItemStack() {
		loading = true;
		try {
			if (stack.hasTagCompound()) {
				readNBT(stack.getTagCompound());
			}
		} finally {
			loading = false;
			dirty = false;
		}
	}

	public void writeItemStack() {
		if (client) {
			return;
		}
		if (isEmpty()) {
			if (stack.hasTagCompound()) {
				stack.getTagCompound().removeTag("Items");
				if (stack.getTagCompound().isEmpty()) {
					stack.setTagCompound(null);
				}
			}
		} else {
			NBTTagCompound compound = stack.getTagCompound();
			if (compound == null) {
				compound = new NBTTagCompound();
				stack.setTagCompound(compound);
			}
			writeNBT(compound);
		}
		dirty = false;
	}

	public void readNBT(NBTTagCompound compound) {
		final NonNullList<ItemStack> list = NonNullList.withSize(getSizeInventory(), ItemStack.EMPTY);
		ItemStackHelper.loadAllItems(compound, list);
		for (int i = 0; i < list.size(); i++) {
			setInventorySlotContents(i, list.get(i));
		}
	}

	public void writeNBT(NBTTagCompound compound) {
		final NonNullList<ItemStack> list = NonNullList.withSize(getSizeInventory(), ItemStack.EMPTY);
		for (int i = 0; i < list.size(); i++) {
			list.set(i, getStackInSlot(i));
		}
		ItemStackHelper.saveAllItems(compound, list);
	}

	public static NonNullList<ItemStack> readItemsFromStack(ItemStack stack, int size) {
		final NonNullList<ItemStack> list = NonNullList.withSize(size, ItemStack.EMPTY);
		if (!stack.isEmpty() && stack.hasTagCompound()) {
			ItemStackHelper.loadAllItems(stack.getTagCompound(), list);
		}
		return list;
	}

	public static int getNestingDepth(ItemStack stack) {
		return getNestingDepth(stack, 0);
	}

	private static int getNestingDepth(ItemStack stack, int guardDepth) {
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			return 0;
		}
		if (guardDepth > 32) {
			return guardDepth;
		}
		int maxChildDepth = 0;
		final NBTTagCompound compound = stack.getTagCompound();
		if (compound != null && compound.hasKey("Items", Constants.NBT.TAG_LIST)) {
			final NBTTagList tagList = compound.getTagList("Items", Constants.NBT.TAG_COMPOUND);
			for (int i = 0; i < tagList.tagCount(); i++) {
				final NBTTagCompound itemTag = tagList.getCompoundTagAt(i);
				final ItemStack child = new ItemStack(itemTag);
				if (!child.isEmpty() && child.getItem() instanceof ItemBackPack) {
					final int childDepth = getNestingDepth(child, guardDepth + 1);
					if (childDepth > maxChildDepth) {
						maxChildDepth = childDepth;
					}
				}
			}
		}
		return 1 + maxChildDepth;
	}

}
