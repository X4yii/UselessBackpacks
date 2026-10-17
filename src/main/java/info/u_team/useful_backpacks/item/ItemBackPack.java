package info.u_team.useful_backpacks.item;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.ContainerBackPack;
import info.u_team.useful_backpacks.enums.EnumBackPacks;
import info.u_team.useful_backpacks.init.UsefulBackPacksCreativeTabs;
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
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

public class ItemBackPack extends Item {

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
		if (!world.isRemote) {
			player.openGui(UsefulBackpacksMod.getInstance(), hand == EnumHand.MAIN_HAND ? 0 : 1, world, 0, 0, 0);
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

	public void removeColor(ItemStack stack) {
		final NBTTagCompound tag = stack.getTagCompound();
		if (tag == null || !tag.hasKey("display", 10)) {
			return;
		}
		final NBTTagCompound displaytag = tag.getCompoundTag("display");
		displaytag.removeTag("color");
		if (displaytag.isEmpty()) {
			tag.removeTag("display");
		}
		if (tag.isEmpty()) {
			stack.setTagCompound(null);
		}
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
		return !(player.openContainer instanceof ContainerBackPack);
	}

}
