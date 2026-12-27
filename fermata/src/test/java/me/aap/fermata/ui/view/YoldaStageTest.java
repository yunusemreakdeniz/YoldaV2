package me.aap.fermata.ui.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class YoldaStageTest {

	@Test
	public void etiketlerAddanAyiklanir() {
		assertEquals("TÜRKİYE GÜNDEMİ 3 KASIM", YoldaStage.tidy("TÜRKİYE GÜNDEMİ 3 KASIM #türkiye #gündem"));
		assertEquals("Şarkı adı", YoldaStage.tidy("Şarkı adı"));
		assertEquals("Bölüm #3", YoldaStage.tidy("Bölüm #3")); // sayı etiketi değil, adın parçası
		assertEquals("C# dersleri", YoldaStage.tidy("C# dersleri"));
		assertEquals("#yolda #radar", YoldaStage.tidy("#yolda #radar")); // yalnız etiketse olduğu gibi
		assertEquals("", YoldaStage.tidy(null));
	}
}
