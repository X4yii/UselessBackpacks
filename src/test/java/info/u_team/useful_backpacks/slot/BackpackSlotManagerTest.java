package info.u_team.useful_backpacks.slot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import javax.annotation.Nonnull;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public class BackpackSlotManagerTest {

	@Before
	@After
	public void resetManager() {
		BackpackSlotManager.clearForTests();
	}

	@Test
	public void testSelectsHighestPriorityAvailableProvider() {
		BackpackSlotManager.registerProvider(mockProvider("legacy", 100, true));
		BackpackSlotManager.registerProvider(mockProvider("bubbles", 200, true));
		BackpackSlotManager.registerProvider(mockProvider("unavailable_top", 300, false));

		final IBackpackSlotProvider active = BackpackSlotManager.resolveActiveProvider();
		assertNotNull(active);
		assertEquals("bubbles", active.getId());
	}

	@Test
	public void testReturnsNullWhenNoProviderAvailable() {
		BackpackSlotManager.registerProvider(mockProvider("bubbles", 200, false));
		BackpackSlotManager.registerProvider(mockProvider("legacy", 100, false));

		assertNull(BackpackSlotManager.resolveActiveProvider());
		assertTrue(BackpackSlotManager.getEquippedBackpack(null).isEmpty());
		assertFalse(BackpackSlotManager.openEquippedBackpack(null));
	}

	private static IBackpackSlotProvider mockProvider(String id, int priority, boolean available) {
		return new IBackpackSlotProvider() {
			@Nonnull
			@Override
			public String getId() {
				return id;
			}

			@Override
			public int getPriority() {
				return priority;
			}

			@Override
			public boolean isAvailable() {
				return available;
			}

			@Nonnull
			@Override
			public ItemStack getEquippedBackpack(@Nonnull EntityPlayer player) {
				return ItemStack.EMPTY;
			}

			@Override
			public boolean openEquippedBackpack(@Nonnull EntityPlayerMP player) {
				return false;
			}
		};
	}

}
