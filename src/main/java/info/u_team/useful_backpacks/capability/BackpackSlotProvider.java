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
		return writeToCompound(instance);
	}

	@Override
	public void deserializeNBT(NBTTagCompound nbt) {
		readFromCompound(instance, nbt);
	}

	static NBTTagCompound writeToCompound(IBackpackSlot instance) {
		final NBTTagCompound compound = new NBTTagCompound();
		final ItemStack stack = instance.getBackpack();
		if (!stack.isEmpty()) {
			compound.setTag("Backpack", stack.writeToNBT(new NBTTagCompound()));
		}
		compound.setString("Owner", instance.getOwnerProvider());
		return compound;
	}

	static void readFromCompound(IBackpackSlot instance, @Nullable NBTTagCompound compound) {
		if (compound != null && compound.hasKey("Backpack")) {
			instance.setBackpack(new ItemStack(compound.getCompoundTag("Backpack")));
		} else {
			instance.setBackpack(ItemStack.EMPTY);
		}
		if (compound != null && compound.hasKey("Owner")) {
			instance.setOwnerProvider(compound.getString("Owner"));
		} else {
			instance.setOwnerProvider(IBackpackSlot.DEFAULT_OWNER);
		}
	}

	public static class Storage implements Capability.IStorage<IBackpackSlot> {
		@Nullable
		@Override
		public NBTBase writeNBT(Capability<IBackpackSlot> capability, IBackpackSlot instance, EnumFacing side) {
			return writeToCompound(instance);
		}

		@Override
		public void readNBT(Capability<IBackpackSlot> capability, IBackpackSlot instance, EnumFacing side, NBTBase nbt) {
			readFromCompound(instance, nbt instanceof NBTTagCompound ? (NBTTagCompound) nbt : null);
		}
	}

}
