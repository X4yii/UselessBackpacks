package info.u_team.useful_backpacks.compat.bubbles;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import baubles.api.BaubleType;
import baubles.api.BaubleTypeImpl;
import baubles.api.BaublesApi;
import baubles.api.IBauble;
import baubles.api.IBaubleType;
import baubles.api.cap.BaublesCapabilities;
import baubles.api.cap.BaublesContainer;
import baubles.api.cap.IBaublesItemHandler;
import baubles.common.init.BaubleTypes;
import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.capability.IBackpackSlot;
import info.u_team.useful_backpacks.compat.baubles.BaublesCompat;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.container.ContainerBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;


final class BubblesCompatImpl {

	static final String PROVIDER_ID = "bubbles";
	private static final ResourceLocation TYPE_ID = new ResourceLocation(UsefulBackPacksConstants.MODID, "backpack");
	private static final ResourceLocation ITEM_CAP_ID = new ResourceLocation(UsefulBackPacksConstants.MODID, "bubbles_bauble");
	private static final IBaubleType BACKPACK_TYPE = new BaubleTypeImpl(TYPE_ID, 7);

	private static final IBauble BUBBLES_BACKPACK_BAUBLE = new IBauble() {
		@Nonnull
		@Override
		public IBaubleType getType(@Nonnull ItemStack itemStack) {
			return BACKPACK_TYPE;
		}

		@Override
		public BaubleType getBaubleType(@Nonnull ItemStack itemstack) {
			return BaubleType.BODY;
		}

		@Override
		public boolean canPutOnSlot(IBaublesItemHandler handler, int slotIndex, IBaubleType slotType, ItemStack stack) {
			if (UselessBackpacksConfig.common.enableDedicatedSlot && (slotType == BACKPACK_TYPE || TYPE_ID.equals(slotType.getRegistryName()))) {
				return true;
			}
			return UselessBackpacksConfig.common.allowBaublesBodySlot && !UselessBackpacksConfig.common.enableDedicatedSlot && slotType == BaubleType.BODY;
		}

		@Override
		public boolean canEquip(ItemStack itemstack, @Nullable EntityLivingBase entity) {
			return true;
		}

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
	};

	private static boolean registered;

	static void registerEvents() {
		if (!registered) {
			registered = true;
			MinecraftForge.EVENT_BUS.register(BubblesCompatImpl.class);
		}
	}

	@SideOnly(Side.CLIENT)
	static void registerClientRender() {

		BaublesCompat.initRenderLayerOnly();
	}

	@SubscribeEvent
	public static void onRegisterBaubleTypes(BaubleTypes.Register event) {
		event.register(BACKPACK_TYPE);
		UsefulBackPacksConstants.LOGGER.info("Registered Bubbles custom slot type: {}", TYPE_ID);
	}

	@SubscribeEvent
	public static void onAttachItemCapabilities(AttachCapabilitiesEvent<ItemStack> event) {
		final ItemStack stack = event.getObject();
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemBackPack)) {
			return;
		}
		if (stack.hasCapability(BaublesCapabilities.CAPABILITY_ITEM_BAUBLE, null)) {
			return;
		}
		event.addCapability(ITEM_CAP_ID, new ICapabilityProvider() {
			@Override
			public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
				return capability == BaublesCapabilities.CAPABILITY_ITEM_BAUBLE;
			}

			@Nullable
			@Override
			public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
				if (capability == BaublesCapabilities.CAPABILITY_ITEM_BAUBLE) {
					return BaublesCapabilities.CAPABILITY_ITEM_BAUBLE.cast(BUBBLES_BACKPACK_BAUBLE);
				}
				return null;
			}
		});
	}

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
		final EntityPlayer player = event.player;
		if (player == null || player.world.isRemote) {
			return;
		}
		if (!UselessBackpacksConfig.common.enableDedicatedSlot) {
			rescueAndRemoveBubblesSlot(player);
			return;
		}
		ensureBackpackSlotExists(player);
		migrateFromLegacyIfNeeded(player);
		updateShadowMirror(player);
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerRespawnEvent event) {
		final EntityPlayer player = event.player;
		if (player == null || player.world.isRemote) {
			return;
		}
		if (!UselessBackpacksConfig.common.enableDedicatedSlot) {
			rescueAndRemoveBubblesSlot(player);
			return;
		}
		ensureBackpackSlotExists(player);
		updateShadowMirror(player);
	}

	
	private static void rescueAndRemoveBubblesSlot(EntityPlayer player) {
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (handler instanceof BaublesContainer) {
			final BaublesContainer container = (BaublesContainer) handler;
			boolean hasDedicatedType = false;
			for (int i = 0; i < container.getSlots(); i++) {
				final IBaubleType slotType = container.getSlotType(i);
				if (slotType != null && TYPE_ID.equals(slotType.getRegistryName())) {
					hasDedicatedType = true;
					final ItemStack stack = container.getStackInSlot(i);
					if (!stack.isEmpty()) {
						final ItemStack rescued = stack.copy();
						container.setStackInSlot(i, ItemStack.EMPTY);
						if (!player.inventory.addItemStackToInventory(rescued)) {
							player.dropItem(rescued, false);
						}
					}
				}
			}
			if (hasDedicatedType) {
				container.set(BACKPACK_TYPE, 0);
				syncSlotLayout(player, container);
			}
		}
		BackpackSlotHandler.setShadowMirror(player, PROVIDER_ID, ItemStack.EMPTY);
	}

	@SubscribeEvent
	public static void onPlayerSaveToFile(PlayerEvent.SaveToFile event) {
		updateShadowMirror(event.getEntityPlayer());
	}

	@SubscribeEvent
	public static void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
		updateShadowMirror(event.player);
	}

	
	private static void migrateFromLegacyIfNeeded(EntityPlayer player) {
		final IBackpackSlot cap = BackpackSlotHandler.getCapability(player);
		if (cap == null || PROVIDER_ID.equals(cap.getOwnerProvider())) {
			return;
		}
		final ItemStack legacyStack = cap.getBackpack();
		if (legacyStack.isEmpty()) {
			cap.setOwnerProvider(PROVIDER_ID);
			return;
		}

		final ItemStack toMove = legacyStack.copy();
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		boolean placed = false;

		if (handler instanceof BaublesContainer) {
			final BaublesContainer container = (BaublesContainer) handler;
			for (int i = 0; i < container.getSlots(); i++) {
				final IBaubleType slotType = container.getSlotType(i);
				if (slotType != null && TYPE_ID.equals(slotType.getRegistryName()) && container.getStackInSlot(i).isEmpty()) {
					container.setStackInSlot(i, toMove);
					placed = true;
					break;
				}
			}
		}

		if (!placed) {
			if (!player.inventory.addItemStackToInventory(toMove)) {
				player.dropItem(toMove, false);
			}
		}

		UsefulBackPacksConstants.LOGGER.info("Migrated equipped backpack for {} from '{}' to '{}'", player.getName(), cap.getOwnerProvider(), PROVIDER_ID);
		cap.setOwnerProvider(PROVIDER_ID);
		cap.setBackpack(ItemStack.EMPTY);
	}

	
	private static void updateShadowMirror(EntityPlayer player) {
		if (player == null || player.world.isRemote) {
			return;
		}
		final ItemStack equipped = getEquippedBackpack(player);
		BackpackSlotHandler.setShadowMirror(player, PROVIDER_ID, equipped);
	}

	private static void ensureBackpackSlotExists(EntityPlayer player) {
		if (!UselessBackpacksConfig.common.autoGrantBubblesSlot || player == null || player.world.isRemote) {
			return;
		}
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (!(handler instanceof BaublesContainer)) {
			return;
		}
		final BaublesContainer container = (BaublesContainer) handler;
		for (int i = 0; i < container.getSlots(); i++) {
			final IBaubleType slotType = container.getSlotType(i);
			if (slotType != null && TYPE_ID.equals(slotType.getRegistryName())) {
				return;
			}
		}
		container.grow(BACKPACK_TYPE, 1);
		syncSlotLayout(player, container);
	}

	private static void syncSlotLayout(EntityPlayer player, BaublesContainer container) {
		if (player instanceof EntityPlayerMP) {
			baubles.common.network.PacketHandler.INSTANCE.sendTo(new baubles.common.network.PacketSyncSlots(container.serializeNBT()), (EntityPlayerMP) player);
		}
	}

	static int findBackpackSlot(EntityPlayer player) {
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (handler == null) {
			return -1;
		}
		int fallbackSlot = -1;
		for (int i = 0; i < handler.getSlots(); i++) {
			final ItemStack stack = handler.getStackInSlot(i);
			if (!stack.isEmpty() && stack.getItem() instanceof ItemBackPack) {
				if (handler instanceof BaublesContainer) {
					final IBaubleType slotType = ((BaublesContainer) handler).getSlotType(i);
					if (slotType != null && TYPE_ID.equals(slotType.getRegistryName())) {
						return i;
					}
				}
				if (!UselessBackpacksConfig.common.enableDedicatedSlot && fallbackSlot < 0) {
					fallbackSlot = i;
				}
			}
		}
		return fallbackSlot;
	}

	@Nonnull
	static ItemStack getEquippedBackpack(EntityPlayer player) {
		final int slot = findBackpackSlot(player);
		if (slot < 0) {
			return ItemStack.EMPTY;
		}
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		return handler != null ? handler.getStackInSlot(slot) : ItemStack.EMPTY;
	}

	static boolean openEquippedBackpack(EntityPlayerMP player) {
		final int slot = findBackpackSlot(player);
		if (slot < 0) {
			return false;
		}
		player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.BAUBLE.getGuiId(), player.world, slot, 0, 0);
		return true;
	}

	private static int findDedicatedBackpackSlot(EntityPlayer player) {
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (!(handler instanceof BaublesContainer)) {
			return -1;
		}
		final BaublesContainer container = (BaublesContainer) handler;
		for (int i = 0; i < container.getSlots(); i++) {
			final IBaubleType slotType = container.getSlotType(i);
			if (slotType != null && TYPE_ID.equals(slotType.getRegistryName())) {
				return i;
			}
		}
		return -1;
	}

	@Nullable
	static ItemStack equipBackpack(EntityPlayerMP player, @Nonnull ItemStack stack) {
		final int slot = UselessBackpacksConfig.common.enableDedicatedSlot ? findDedicatedBackpackSlot(player) : findBodyBackpackSlot(player);
		if (slot < 0) {
			return null;
		}
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (!(handler instanceof BaublesContainer)) {
			return null;
		}
		final BaublesContainer container = (BaublesContainer) handler;
		syncSlotLayout(player, container);
		final ItemStack previous = container.getStackInSlot(slot);
		final ItemStack previousCopy = previous.isEmpty() ? ItemStack.EMPTY : previous.copy();
		container.setStackInSlot(slot, stack.copy());
		if (UselessBackpacksConfig.common.enableDedicatedSlot) {
			BackpackSlotHandler.setShadowMirror(player, PROVIDER_ID, stack);
			BackpackSlotHandler.syncToSelfAndTracking(player);
		}
		return previousCopy;
	}

	private static int findBodyBackpackSlot(EntityPlayer player) {
		if (!UselessBackpacksConfig.common.allowBaublesBodySlot || UselessBackpacksConfig.common.enableDedicatedSlot) {
			return -1;
		}
		final IBaublesItemHandler handler = BaublesApi.getBaublesHandler(player);
		if (!(handler instanceof BaublesContainer)) {
			return -1;
		}
		final BaublesContainer container = (BaublesContainer) handler;
		for (int i = 0; i < container.getSlots(); i++) {
			final IBaubleType slotType = container.getSlotType(i);
			if (slotType == BaubleType.BODY) {
				return i;
			}
		}
		return -1;
	}

	private BubblesCompatImpl() {
	}

}
