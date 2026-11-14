package info.u_team.useful_backpacks.network;

import info.u_team.useful_backpacks.capability.BackpackSlotHandler;
import info.u_team.useful_backpacks.capability.IBackpackSlot;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PacketSyncBackpackSlot implements IMessage {

	private int entityId;
	private ItemStack stack = ItemStack.EMPTY;

	public PacketSyncBackpackSlot() {
	}

	public PacketSyncBackpackSlot(int entityId, ItemStack stack) {
		this.entityId = entityId;
		this.stack = stack == null ? ItemStack.EMPTY : stack;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		entityId = buf.readInt();
		stack = ByteBufUtils.readItemStack(buf);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(entityId);
		ByteBufUtils.writeItemStack(buf, stack);
	}

	public static class Handler implements IMessageHandler<PacketSyncBackpackSlot, IMessage> {

		@Override
		public IMessage onMessage(PacketSyncBackpackSlot message, MessageContext ctx) {
			handleClient(message.entityId, message.stack);
			return null;
		}

		@SideOnly(Side.CLIENT)
		private static void handleClient(int entityId, ItemStack stack) {
			final Minecraft mc = Minecraft.getMinecraft();
			mc.addScheduledTask(() -> {
				if (mc.world == null) {
					return;
				}
				final Entity entity = mc.world.getEntityByID(entityId);
				if (entity instanceof EntityPlayer) {
					final IBackpackSlot cap = BackpackSlotHandler.getCapability((EntityPlayer) entity);
					if (cap != null) {
						cap.setBackpack(stack);
					}
				}
			});
		}
	}

}
