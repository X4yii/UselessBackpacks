package info.u_team.useful_backpacks.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

import net.minecraft.item.EnumDyeColor;

public class BackpackColorUtilTest {

	@Test
	public void testEmptyInputReturnsDefaultColor() {
		assertEquals(BackpackColorUtil.DEFAULT_COLOR, BackpackColorUtil.mixColors(null, Collections.emptyList()));
	}

	@Test
	public void testPureBlackDoesNotDivideByZero() {
		final int color = BackpackColorUtil.mixColors(null, Collections.singletonList(new float[] { 0.0F, 0.0F, 0.0F }));
		assertEquals(0x000000, color);
	}

	@Test
	public void testSingleColorPreserved() {
		final int color = BackpackColorUtil.mixColors(null, Collections.singletonList(new float[] { 1.0F, 0.0F, 0.0F }));
		assertEquals(0xFF0000, color);
	}

	@Test
	public void testMixBaseAndAddedColor() {
		final int color = BackpackColorUtil.mixColors(0xFF0000, Collections.singletonList(new float[] { 0.0F, 0.0F, 1.0F }));
		assertEquals(0xFF00FF, color);
	}

	@Test
	public void testFourMatchingWoolsMatchExactDyeRgbForAllColors() {
		for (final EnumDyeColor dye : EnumDyeColor.values()) {
			final float[] rgb = dye.getColorComponentValues();
			final List<float[]> fourWools = Arrays.asList(rgb, rgb, rgb, rgb);
			final int expected = BackpackColorUtil.getDyeRgb(dye);
			final int actual = BackpackColorUtil.mixColors(null, fourWools);
			assertEquals("Color mismatch for " + dye.getName(), expected, actual);
		}
	}

	@Test
	public void testAreAllWhite() {
		assertTrue(BackpackColorUtil.areAllWhite(Collections.emptyList()));
		assertTrue(BackpackColorUtil.areAllWhite(Arrays.asList(EnumDyeColor.WHITE, EnumDyeColor.WHITE)));
		assertFalse(BackpackColorUtil.areAllWhite(Arrays.asList(EnumDyeColor.WHITE, EnumDyeColor.RED)));
	}

}
