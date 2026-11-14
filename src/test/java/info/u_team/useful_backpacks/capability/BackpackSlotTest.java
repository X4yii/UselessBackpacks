package info.u_team.useful_backpacks.capability;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import info.u_team.useful_backpacks.container.BackpackSource;
import net.minecraft.item.ItemStack;

public class BackpackSlotTest {

	@Test
	public void testDefaultSlotIsEmpty() {
		final BackpackSlotImpl slot = new BackpackSlotImpl();
		assertTrue(slot.getBackpack().isEmpty());
	}

	@Test
	public void testSetNullBecomesEmpty() {
		final BackpackSlotImpl slot = new BackpackSlotImpl();
		slot.setBackpack(null);
		assertTrue(slot.getBackpack().isEmpty());
	}

	@Test
	public void testCopyFromNullClearsSlot() {
		final BackpackSlotImpl slot = new BackpackSlotImpl();
		slot.copyFrom(null);
		assertEquals(ItemStack.EMPTY, slot.getBackpack());
	}

	@Test
	public void testDedicatedSourceGuiIdLookup() {
		assertEquals(BackpackSource.DEDICATED_SLOT, BackpackSource.byGuiId(4));
		assertNull(BackpackSource.byGuiId(99));
	}

}
