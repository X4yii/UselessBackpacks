package info.u_team.useful_backpacks.container;

import java.util.List;
import java.util.Map;

import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.inventory.InventoryBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import invtweaks.api.container.ChestContainer;
import invtweaks.api.container.ChestContainer.RowSizeCallback;
import invtweaks.api.container.ContainerSection;
import invtweaks.api.container.ContainerSectionCallback;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Optional;

@ChestContainer
public class ContainerBackPack extends Container {

	private final IInventory inventory;
	private final EnumBackPacks type;
	private final BackpackSource source;
	private final int sourceSlotIndex;

	public ContainerBackPack(IInventory inventory, InventoryPlayer inventoryplayer, EnumBackPacks type, BackpackSource source, int sourceSlotIndex) {
		this.inventory = inventory;
		this.type = type;
		this.source = source;
		this.sourceSlotIndex = sourceSlotIndex;

		int x_backpackinv = 0;
		int y_backpackinv = 0;

		int x_playerinv = 0;
		int y_playerinv = 0;

		switch (type) {
		case SMALL:
			x_backpackinv = 44;
			y_backpackinv = 24;

			x_playerinv = 8;
			y_playerinv = 82;
			break;
		case MEDIUM:
			x_backpackinv = 8;
			y_backpackinv = 24;

			x_playerinv = 8;
			y_playerinv = 136;
			break;
		case LARGE:
			x_backpackinv = 8;
			y_backpackinv = 24;

			x_playerinv = 44;
			y_playerinv = 190;
			break;
		}

		drawBackPackInventory(inventory, x_backpackinv, y_backpackinv);
		drawPlayerInventory(inventoryplayer, x_playerinv, y_playerinv);
	}

	public EnumBackPacks getBackpackType() {
		return type;
	}

	public BackpackSource getSource() {
		return source;
	}

	public int getSourceSlotIndex() {
		return sourceSlotIndex;
	}

	public ItemStack getOpenBackpackStack() {
		if (inventory instanceof InventoryBackPack) {
			return ((InventoryBackPack) inventory).getStack();
		}
		return ItemStack.EMPTY;
	}

	public void drawBackPackInventory(IInventory inventory, int x_offset, int y_offset) {
		for (int height = 0; height < type.getSizeY(); height++) {
			for (int width = 0; width < type.getSizeX(); width++) {
				addSlotToContainer(new SlotBackpack(inventory, width + height * type.getSizeX(), width * 18 + x_offset, height * 18 + y_offset));
			}
		}
	}

	public void drawPlayerInventory(InventoryPlayer inventory, int x_offset, int y_offset) {
		for (int height = 0; height < 4; height++) {
			for (int width = 0; width < 9; width++) {
				if (height == 3) {
					addSlotToContainer(new Slot(inventory, width, width * 18 + x_offset, height * 18 + 4 + y_offset));
					continue;
				}
				addSlotToContainer(new Slot(inventory, width + height * 9 + 9, width * 18 + x_offset, height * 18 + y_offset));
			}
		}
	}

	public boolean isLockedPlayerSlot(InventoryPlayer inv, int playerSlotIndex) {
		if (source == BackpackSource.MAIN_HAND) {
			return playerSlotIndex == inv.currentItem;
		}
		if (source == BackpackSource.INVENTORY) {
			return playerSlotIndex == sourceSlotIndex;
		}
		return false;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		final ItemStack currentItem = source.resolveStack(player, sourceSlotIndex);
		if (inventory instanceof InventoryBackPack) {
			final ItemStack stack = ((InventoryBackPack) inventory).getStack();
			return !stack.isEmpty() && stack.getItem() instanceof ItemBackPack && currentItem == stack;
		}
		return !currentItem.isEmpty() && currentItem.getItem() instanceof ItemBackPack;
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		if (inventory instanceof InventoryBackPack) {
			((InventoryBackPack) inventory).saveIfDirty();
		}
	}

	@Override
	public void onContainerClosed(EntityPlayer playerIn) {
		super.onContainerClosed(playerIn);
		if (inventory instanceof InventoryBackPack) {
			((InventoryBackPack) inventory).saveIfDirty();
		}
		if (source == BackpackSource.DEDICATED_SLOT && playerIn instanceof EntityPlayerMP) {
			BackpackSlotHandler.syncToSelfAndTracking((EntityPlayerMP) playerIn);
		}
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
		ItemStack itemstack = ItemStack.EMPTY;
		final Slot slot = this.inventorySlots.get(index);

		if (slot != null && slot.getHasStack()) {
			if (slot.inventory == playerIn.inventory && isLockedPlayerSlot(playerIn.inventory, slot.getSlotIndex())) {
				return ItemStack.EMPTY;
			}

			final ItemStack itemstack1 = slot.getStack();
			itemstack = itemstack1.copy();

			if (index < type.getCount()) {
				if (!this.mergeItemStack(itemstack1, type.getCount(), this.inventorySlots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				if (!SlotBackpack.canInsertStack(itemstack1)) {
					return ItemStack.EMPTY;
				}
				if (!this.mergeItemStack(itemstack1, 0, type.getCount(), false)) {
					return ItemStack.EMPTY;
				}
			}

			if (itemstack1.isEmpty()) {
				slot.putStack(ItemStack.EMPTY);
			} else {
				slot.onSlotChanged();
			}

			if (itemstack1.getCount() == itemstack.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(playerIn, itemstack1);
		}
		return itemstack;
	}

	@Override
	public ItemStack slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
		final Slot tmpSlot = (slotId >= 0 && slotId < inventorySlots.size()) ? inventorySlots.get(slotId) : null;

		if (tmpSlot != null && tmpSlot.inventory == player.inventory && isLockedPlayerSlot(player.inventory, tmpSlot.getSlotIndex())) {
			return ItemStack.EMPTY;
		}

		if (clickTypeIn == ClickType.SWAP) {
			if (isLockedPlayerSlot(player.inventory, dragType)) {
				return ItemStack.EMPTY;
			}
			final ItemStack hotbarStack = player.inventory.getStackInSlot(dragType);
			final ItemStack currentItem = source.resolveStack(player, sourceSlotIndex);
			if (!currentItem.isEmpty() && hotbarStack == currentItem) {
				return ItemStack.EMPTY;
			}
		}

		return super.slotClick(slotId, dragType, clickTypeIn, player);
	}


	@RowSizeCallback
	@Optional.Method(modid = "inventorytweaks")
	public int getRowSize() {
		return type.getSizeX();
	}

	@ContainerSectionCallback
	@Optional.Method(modid = "inventorytweaks")
	public Map<ContainerSection, List<Slot>> getContainerSections() {
		final Map<ContainerSection, List<Slot>> slots = new Object2ObjectOpenHashMap<>();

		slots.put(ContainerSection.CHEST, inventorySlots.subList(0, type.getCount()));
		slots.put(ContainerSection.INVENTORY, inventorySlots.subList(type.getCount(), inventorySlots.size()));
		slots.put(ContainerSection.INVENTORY_NOT_HOTBAR, inventorySlots.subList(type.getCount(), inventorySlots.size() - 9));
		slots.put(ContainerSection.INVENTORY_HOTBAR, inventorySlots.subList(inventorySlots.size() - 9, inventorySlots.size()));

		return slots;
	}

}
