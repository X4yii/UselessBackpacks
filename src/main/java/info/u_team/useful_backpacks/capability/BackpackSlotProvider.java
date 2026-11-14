package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

public class BackpackSlotProvider implements ICapabilitySerializable<NBTTagCompound> {

	@CapabilityInject(IBackpackSlot.class)
	public static Capability<IBackpackSlot> BACKPACK_SLOT_CAP = null;

	private final IBackpackSlot instance = new BackpackSlotImpl();

	@Override
	public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
		return BACKPACK_SLOT_CAP != null && capability == BACKPACK_SLOT_CAP;
	}

	@Nullable
	@Override
	public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
		if (hasCapability(capability, facing)) {
			return BACKPACK_SLOT_CAP.cast(instance);
		}
		return null;
	}

	@Override
	public NBTTagCompound serializeNBT() {
		final NBTTagCompound compound = new NBTTagCompound();
		final ItemStack stack = instance.getBackpack();
		if (!stack.isEmpty()) {
			compound.setTag("Backpack", stack.writeToNBT(new NBTTagCompound()));
		}
		return compound;
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
		if (nbt != null && nbt.hasKey("Backpack")) {
			instance.setBackpack(new ItemStack(nbt.getCompoundTag("Backpack")));
		} else {
			instance.setBackpack(ItemStack.EMPTY);
		}
	}

	public static class Storage implements Capability.IStorage<IBackpackSlot> {
		@Nullable
		@Override
		public NBTBase writeNBT(Capability<IBackpackSlot> capability, IBackpackSlot instance, EnumFacing side) {
			final NBTTagCompound compound = new NBTTagCompound();
			final ItemStack stack = instance.getBackpack();
			if (!stack.isEmpty()) {
				compound.setTag("Backpack", stack.writeToNBT(new NBTTagCompound()));
			}
			return compound;
		}

		@Override
		public void readNBT(Capability<IBackpackSlot> capability, IBackpackSlot instance, EnumFacing side, NBTBase nbt) {
			if (nbt instanceof NBTTagCompound && ((NBTTagCompound) nbt).hasKey("Backpack")) {
				instance.setBackpack(new ItemStack(((NBTTagCompound) nbt).getCompoundTag("Backpack")));
			} else {
				instance.setBackpack(ItemStack.EMPTY);
			}
		}
	}

}
