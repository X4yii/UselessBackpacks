package info.u_team.useful_backpacks.network;

import info.u_team.useful_backpacks.UsefulBackpacksMod;
import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.config.UselessBackpacksConfig;
import info.u_team.useful_backpacks.container.BackpackSource;
import info.u_team.useful_backpacks.container.ContainerBackPack;
import info.u_team.useful_backpacks.item.ItemBackPack;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketInteractBackpackSlot implements IMessage {

	public enum Action {
		CLICK,
		SHIFT_CLICK,
		RIGHT_CLICK
	}

	private Action action = Action.CLICK;

	public PacketInteractBackpackSlot() {
	}

	public PacketInteractBackpackSlot(Action action) {
		this.action = action == null ? Action.CLICK : action;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		final int ord = buf.readByte();
		final Action[] values = Action.values();
		action = (ord >= 0 && ord < values.length) ? values[ord] : Action.CLICK;
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(action.ordinal());
	}

	public static class Handler implements IMessageHandler<PacketInteractBackpackSlot, IMessage> {

		@Override
		public IMessage onMessage(PacketInteractBackpackSlot message, MessageContext ctx) {
			final EntityPlayerMP player = ctx.getServerHandler().player;
			player.getServerWorld().addScheduledTask(() -> handleInteraction(player, message.action));
			return null;
		}

		private static void handleInteraction(EntityPlayerMP player, Action action) {
			if (player == null || !player.isEntityAlive() || !UselessBackpacksConfig.common.enableDedicatedSlot) {
				return;
			}
			if (player.openContainer instanceof ContainerBackPack) {
				return;
			}

			final ItemStack equipped = BackpackSlotHandler.getEquippedBackpack(player);
			final ItemStack cursor = player.inventory.getItemStack();

			switch (action) {
			case RIGHT_CLICK:
				if (!equipped.isEmpty() && equipped.getItem() instanceof ItemBackPack) {
					player.openGui(UsefulBackpacksMod.getInstance(), BackpackSource.DEDICATED_SLOT.getGuiId(), player.world, 0, 0, 0);
				}
				break;

			case SHIFT_CLICK:
				if (!equipped.isEmpty()) {
					final ItemStack copy = equipped.copy();
					if (player.inventory.addItemStackToInventory(copy)) {
						BackpackSlotHandler.setEquippedBackpack(player, ItemStack.EMPTY);
						player.openContainer.detectAndSendChanges();
					}
				}
				break;

			case CLICK:
			default:
				if (cursor.isEmpty()) {
					if (!equipped.isEmpty()) {
						player.inventory.setItemStack(equipped.copy());
						BackpackSlotHandler.setEquippedBackpack(player, ItemStack.EMPTY);
						player.updateHeldItem();
						player.openContainer.detectAndSendChanges();
					}
				} else if (cursor.getItem() instanceof ItemBackPack) {
					final ItemStack toEquip = cursor.copy();
					toEquip.setCount(1);
					if (equipped.isEmpty()) {
						cursor.shrink(1);
						player.inventory.setItemStack(cursor.isEmpty() ? ItemStack.EMPTY : cursor);
					} else if (cursor.getCount() == 1) {
						player.inventory.setItemStack(equipped.copy());
					} else {
						return;
					}
					BackpackSlotHandler.setEquippedBackpack(player, toEquip);
					player.updateHeldItem();
					player.openContainer.detectAndSendChanges();
				}
				break;
			}
		}
	}

}
