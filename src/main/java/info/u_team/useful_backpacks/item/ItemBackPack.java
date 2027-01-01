package info.u_team.useful_backpacks.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.container.ContainerBackPack;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.init.UsefulBackPacksCreativeTabs;
import info.u_team.useful_backpacks.slot.BackpackSlotManager;
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Optional.Interface(iface = "baubles.api.IBauble", modid = "baubles")
public class ItemBackPack extends Item implements IBauble {

	public ItemBackPack(String name) {
		setRegistryName(new ResourceLocation(UsefulBackPacksConstants.MODID, name));
		setTranslationKey(UsefulBackPacksConstants.MODID + "." + name);
		setCreativeTab(UsefulBackPacksCreativeTabs.TAB);
		setMaxStackSize(1);
		setHasSubtypes(true);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		if (player == null || hand == null) {
			return new ActionResult<>(EnumActionResult.FAIL, ItemStack.EMPTY);
		}
		final ItemStack held = player.getHeldItem(hand);
		if (!world.isRemote) {
			if (hand == EnumHand.MAIN_HAND && player.isSneaking() && UselessBackpacksConfig.common.shiftClickEquipBackpack && player instanceof EntityPlayerMP) {
				final EntityPlayerMP serverPlayer = (EntityPlayerMP) player;
				final ItemStack previous = BackpackSlotManager.equipBackpack(serverPlayer, held.copy());
				if (previous != null) {
					player.inventory.setInventorySlotContents(player.inventory.currentItem, previous);
					serverPlayer.updateHeldItem();
					player.openContainer.detectAndSendChanges();
				}
			} else {
				final BackpackSource source = hand == EnumHand.MAIN_HAND ? BackpackSource.MAIN_HAND : BackpackSource.OFF_HAND;
				player.openGui(UsefulBackpacksMod.getInstance(), source.getGuiId(), world, 0, 0, 0);
			}
		}
		return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
	}

	@Override
	public int getMetadata(int damage) {
		return damage;
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged || !ItemStack.areItemsEqual(oldStack, newStack);
	}

	public int getColor(ItemStack stack) {
		final NBTTagCompound tag = stack.getTagCompound();
		if (tag != null) {
			final NBTTagCompound displaytag = tag.getCompoundTag("display");
			if (displaytag.hasKey("color", 3)) {
				return displaytag.getInteger("color");
			}
		}
		return BackpackColorUtil.DEFAULT_COLOR;
	}

	public void setColor(ItemStack stack, int color) {
		NBTTagCompound tag = stack.getTagCompound();
		if (tag == null) {
			tag = new NBTTagCompound();
			stack.setTagCompound(tag);
		}
		if (!tag.hasKey("display", 10)) {
			tag.setTag("display", new NBTTagCompound());
		}
		tag.getCompoundTag("display").setInteger("color", color);
	}

	public boolean hasColor(ItemStack stack) {
		final NBTTagCompound tag = stack.getTagCompound();
		return tag != null && tag.hasKey("display", 10) && tag.getCompoundTag("display").hasKey("color", 3);
	}

	@Override
	public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
		if (!isInCreativeTab(tab)) {
			return;
		}
		for (int i = 0; i < EnumBackPacks.values().length; i++) {
			items.add(new ItemStack(this, 1, i));
		}
		for (final EnumDyeColor color : EnumDyeColor.values()) {
			final int rgb = BackpackColorUtil.getDyeRgb(color);
			for (int i = 0; i < EnumBackPacks.values().length; i++) {
				final ItemStack dyedstack = new ItemStack(this, 1, i);
				setColor(dyedstack, rgb);
				items.add(dyedstack);
			}
		}
	}

	@Override
	public String getTranslationKey(ItemStack stack) {
		final EnumBackPacks type = EnumBackPacks.byMetadata(stack.getMetadata());
		return UsefulBackPacksConstants.MODID + ":item.backpack." + type.getName();
	}

	@Override
	public NBTTagCompound getNBTShareTag(ItemStack stack) {
		if (UselessBackpacksConfig.server.shareAllNBTData) {
			return super.getNBTShareTag(stack);
		}
		if (!stack.hasTagCompound()) {
			return null;
		}
		final NBTTagCompound compound = stack.getTagCompound().copy();
		compound.removeTag("Items");
		if (compound.isEmpty()) {
			return null;
		}
		return compound;
	}

	@Override
	public boolean onDroppedByPlayer(ItemStack item, EntityPlayer player) {
		if (player != null && player.openContainer instanceof ContainerBackPack) {
			final ItemStack openStack = ((ContainerBackPack) player.openContainer).getOpenBackpackStack();
			if (openStack == item) {
				return false;
			}
		}
		return true;
	}


	@Optional.Method(modid = "baubles")
	@Override
	public BaubleType getBaubleType(ItemStack itemstack) {
		return BaubleType.BODY;
	}

	@Optional.Method(modid = "baubles")
	@Override
	public boolean canEquip(ItemStack itemstack, EntityLivingBase player) {
		return UselessBackpacksConfig.common.allowBaublesBodySlot && !UselessBackpacksConfig.common.enableDedicatedSlot;
	}

	@Optional.Method(modid = "baubles")
	@Override
	public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
		if (player instanceof EntityPlayer && ((EntityPlayer) player).openContainer instanceof ContainerBackPack) {
			final ContainerBackPack container = (ContainerBackPack) ((EntityPlayer) player).openContainer;
			if (container.getSource() == BackpackSource.BAUBLE && container.getOpenBackpackStack() == itemstack) {
				return false;
			}
		}
		return true;
	}

}
