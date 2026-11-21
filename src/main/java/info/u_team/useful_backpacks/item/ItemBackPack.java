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
import info.u_team.useful_backpacks.util.BackpackColorUtil;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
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
	public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, EnumHand hand) {
		if (!UselessBackpacksConfig.common.allowCauldronWashing) {
			return EnumActionResult.PASS;
		}
		final ItemStack stack = player.getHeldItem(hand);
		if (!hasColor(stack)) {
			return EnumActionResult.PASS;
		}
		final IBlockState state = world.getBlockState(pos);
		if (state.getBlock() == Blocks.CAULDRON) {
			final int level = state.getValue(BlockCauldron.LEVEL);
			if (level > 0) {
				if (!world.isRemote) {
					removeColor(stack);
					Blocks.CAULDRON.setWaterLevel(world, pos, state, level - 1);
					player.addStat(StatList.ARMOR_CLEANED);
				}
				return EnumActionResult.SUCCESS;
			}
		}
		return EnumActionResult.PASS;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
		if (player == null || hand == null) {
			return new ActionResult<>(EnumActionResult.FAIL, ItemStack.EMPTY);
		}
		final ItemStack held = player.getHeldItem(hand);
		if (!world.isRemote) {
			final BackpackSource source = hand == EnumHand.MAIN_HAND ? BackpackSource.MAIN_HAND : BackpackSource.OFF_HAND;
			player.openGui(UsefulBackpacksMod.getInstance(), source.getGuiId(), world, 0, 0, 0);
		}
		return new ActionResult<>(EnumActionResult.SUCCESS, held);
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
		return UselessBackpacksConfig.common.allowBaublesBodySlot;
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
