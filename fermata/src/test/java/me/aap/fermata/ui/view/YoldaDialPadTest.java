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
}
