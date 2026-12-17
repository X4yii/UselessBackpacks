package info.u_team.useful_backpacks.capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import info.u_team.useful_backpacks.UsefulBackPacksConstants;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.network.PacketHandler;
import info.u_team.useful_backpacks.network.PacketSyncBackpackSlot;
import info.u_team.useful_backpacks.slot.BackpackSlotManager;
import info.u_team.useful_backpacks.slot.IBackpackSlotProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;

@Mod.EventBusSubscriber(modid = UsefulBackPacksConstants.MODID)
public final class BackpackSlotHandler {

	public static final ResourceLocation CAPABILITY_ID = new ResourceLocation(UsefulBackPacksConstants.MODID, "backpack_slot");

	public static void register() {
		CapabilityManager.INSTANCE.register(IBackpackSlot.class, new BackpackSlotProvider.Storage(), BackpackSlotImpl::new);
	}

	@Nullable
	public static IBackpackSlot getCapability(EntityPlayer player) {
		if (player == null || BackpackSlotProvider.BACKPACK_SLOT_CAP == null) {
			return null;
		}
		return player.getCapability(BackpackSlotProvider.BACKPACK_SLOT_CAP, null);
	}

	@Nonnull
	public static ItemStack getEquippedBackpack(EntityPlayer player) {
		final IBackpackSlot cap = getCapability(player);
		return cap != null ? cap.getBackpack() : ItemStack.EMPTY;
	}

	public static void setEquippedBackpack(EntityPlayer player, @Nonnull ItemStack stack) {
		final IBackpackSlot cap = getCapability(player);
		if (cap != null) {
			cap.setBackpack(stack);
			cap.setOwnerProvider(IBackpackSlot.DEFAULT_OWNER);
			if (player instanceof EntityPlayerMP) {
				syncToSelfAndTracking((EntityPlayerMP) player);
			}
		}
	}

	/**
	 * Updates the capability as a shadow mirror owned by an external slot provider (e.g. Bubbles)
	 * so switching back to Legacy Baubles or Standalone never loses the backpack.
	 */
	public static void setShadowMirror(EntityPlayer player, @Nonnull String ownerProvider, @Nonnull ItemStack stack) {
		final IBackpackSlot cap = getCapability(player);
		if (cap != null) {
			cap.setOwnerProvider(ownerProvider);
			cap.setBackpack(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
		}
	}

	public static void syncToSelfAndTracking(EntityPlayerMP player) {
		final PacketSyncBackpackSlot packet = new PacketSyncBackpackSlot(player.getEntityId(), getEquippedBackpack(player));
		PacketHandler.INSTANCE.sendTo(packet, player);
		PacketHandler.INSTANCE.sendToAllTracking(packet, player);
	}

	private static boolean isLegacyProviderActive() {
		final IBackpackSlotProvider active = BackpackSlotManager.getActiveProvider();
		return active != null && IBackpackSlot.DEFAULT_OWNER.equals(active.getId());
	}

	@SubscribeEvent
	public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
		if (event.getObject() instanceof EntityPlayer) {
			event.addCapability(CAPABILITY_ID, new BackpackSlotProvider());
		}
	}

	@SubscribeEvent
	public static void onPlayerClone(PlayerEvent.Clone event) {
		final EntityPlayer original = event.getOriginal();
		final EntityPlayer clone = event.getEntityPlayer();
		if (!event.isWasDeath() || clone.world.getGameRules().getBoolean("keepInventory")) {
			final IBackpackSlot oldCap = getCapability(original);
			final IBackpackSlot newCap = getCapability(clone);
			if (oldCap != null && newCap != null) {
				newCap.copyFrom(oldCap);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onPlayerDrops(PlayerDropsEvent event) {
		final EntityPlayer player = event.getEntityPlayer();
		if (player.world.isRemote || player.world.getGameRules().getBoolean("keepInventory")) {
			return;
		}
		// Only drop from IBackpackSlot when Legacy Baubles owns the slot; Bubbles handles its own drops.
		if (!isLegacyProviderActive()) {
			return;
		}
		final IBackpackSlot cap = getCapability(player);
		if (cap != null && !cap.getBackpack().isEmpty()) {
			final ItemStack dropped = cap.getBackpack().copy();
			cap.setBackpack(ItemStack.EMPTY);
			if (player instanceof EntityPlayerMP) {
				syncToSelfAndTracking((EntityPlayerMP) player);
			}
			// Create the EntityItem without spawning it into the world directly.
			// ForgeEventFactory.onPlayerDrops spawns event.getDrops() if uncancelled,
			// while grave mods (e.g. OpenBlocks Graves) consume event.getDrops() and cancel the event.
			final EntityItem entityItem = new EntityItem(player.world, player.posX, player.posY + 0.5D, player.posZ, dropped);
			entityItem.setDefaultPickupDelay();
			final float speed = player.world.rand.nextFloat() * 0.5F;
			final float angle = player.world.rand.nextFloat() * ((float) Math.PI * 2.0F);
			entityItem.motionX = -Math.sin(angle) * speed;
			entityItem.motionZ = Math.cos(angle) * speed;
			entityItem.motionY = 0.2D;
			event.getDrops().add(entityItem);
		}
	}

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerLoggedInEvent event) {
		if (!(event.player instanceof EntityPlayerMP)) {
			return;
		}
		final EntityPlayerMP player = (EntityPlayerMP) event.player;
		final IBackpackSlot cap = getCapability(player);
		final IBackpackSlotProvider active = BackpackSlotManager.getActiveProvider();

		if (cap != null && !cap.getBackpack().isEmpty()) {
			if (active == null || !UselessBackpacksConfig.common.enableDedicatedSlot) {
				// No slot provider active or dedicated slot disabled: return trapped backpack to player inventory
				final ItemStack rescued = cap.getBackpack().copy();
				cap.setBackpack(ItemStack.EMPTY);
				cap.setOwnerProvider(IBackpackSlot.DEFAULT_OWNER);
				if (!player.inventory.addItemStackToInventory(rescued)) {
					player.dropItem(rescued, false);
				}
				player.inventoryContainer.detectAndSendChanges();
				UsefulBackPacksConstants.LOGGER.info("Returned equipped backpack to {} (dedicated slot unavailable/disabled)", player.getName());
			} else if (IBackpackSlot.DEFAULT_OWNER.equals(active.getId()) && !IBackpackSlot.DEFAULT_OWNER.equals(cap.getOwnerProvider())) {
				// Migrated from Bubbles (or another provider) -> Legacy Baubles: adopt the mirrored stack
				UsefulBackPacksConstants.LOGGER.info("Migrated equipped backpack for {} from '{}' to '{}'", player.getName(), cap.getOwnerProvider(), active.getId());
				cap.setOwnerProvider(IBackpackSlot.DEFAULT_OWNER);
			}
		}

		syncToSelfAndTracking(player);
	}

	@SubscribeEvent
	public static void onPlayerRespawn(PlayerRespawnEvent event) {
		if (event.player instanceof EntityPlayerMP) {
			syncToSelfAndTracking((EntityPlayerMP) event.player);
		}
	}

	@SubscribeEvent
	public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
		if (event.player instanceof EntityPlayerMP) {
			syncToSelfAndTracking((EntityPlayerMP) event.player);
		}
	}

	@SubscribeEvent
	public static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getTarget() instanceof EntityPlayer && event.getEntityPlayer() instanceof EntityPlayerMP) {
			final EntityPlayer target = (EntityPlayer) event.getTarget();
			final PacketSyncBackpackSlot packet = new PacketSyncBackpackSlot(target.getEntityId(), getEquippedBackpack(target));
			PacketHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) event.getEntityPlayer());
		}
	}

	private BackpackSlotHandler() {
	}

}
