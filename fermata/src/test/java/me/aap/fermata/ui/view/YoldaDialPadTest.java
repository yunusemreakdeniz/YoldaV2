package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Numara tuşla: yazarken gruplama ve tuşların altındaki harfler. */
public class YoldaDialPadTest {

	@Test
	public void gruplama() {
		assertEquals("0532 123 45 67", YoldaDialPad.group("05321234567"));
		assertEquals("0216", YoldaDialPad.group("0216"));
		assertEquals("0216 555", YoldaDialPad.group("0216555"));
		assertEquals("+905321234567", YoldaDialPad.group("+905321234567"));
		assertEquals("112", YoldaDialPad.group("112"));
	}

	@Test
	public void harfler() {
		assertEquals("", YoldaDialPad.letters('1'));
		assertEquals("ABC", YoldaDialPad.letters('2'));
		assertEquals("PQRS", YoldaDialPad.letters('7'));
		assertEquals("WXYZ", YoldaDialPad.letters('9'));
		assertEquals("+", YoldaDialPad.letters('0'));
		assertEquals("", YoldaDialPad.letters('#'));
	}

	@org.junit.Test
	public void yerlesim() {
		// gerçek araç (800x400 dp ekran, gövde ~ 700x340): yan yana, büyük tuş
		org.junit.Assert.assertTrue(YoldaDialPad.isWide(700, 340));
		int[] car = YoldaDialPad.wideSizes(700, 340);
		org.junit.Assert.assertTrue("araçta tuş boyu " + car[0], car[0] >= 56);
		org.junit.Assert.assertTrue("araçta tuş eni " + car[1], (car[1] - 30) / 3 >= 80);
		org.junit.Assert.assertTrue("sol panele yer kalmalı", 700 - 48 - 24 - car[1] >= 250);
		// kısa küçük yatay (400x320): alt alta sığmaz, yan yana
		org.junit.Assert.assertTrue(YoldaDialPad.isWide(400, 320));
		int[] small = YoldaDialPad.wideSizes(400, 320);
		org.junit.Assert.assertTrue((small[1] - 30) / 3 >= 40);
		org.junit.Assert.assertTrue("sol panel en az 160 dp", 400 - 48 - 24 - small[1] >= 160);
		org.junit.Assert.assertTrue(4 * small[0] + 40 + 36 <= 320);
		// telefon dik ve geniş tablet
		org.junit.Assert.assertFalse(YoldaDialPad.isWide(360, 640));
		org.junit.Assert.assertTrue(YoldaDialPad.isWide(1000, 600));
		org.junit.Assert.assertFalse(YoldaDialPad.isWide(500, 460));
	}
}
