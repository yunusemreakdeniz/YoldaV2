# yolda-car-keyboard-driving

> YoldaV2 araç klavyesi kullanıcı isteğiyle sürüşte de açılır; eski "yalnız parkta" kuralı kaldırıldı

6 Aralık 2026: kullanıcı "hareket halindeyken de açılsın" dedi. YoldaCarKeyboard.DRIVING = true (commit 3880c5e, tasarim); sürüşte toast/sesle yazmaya düşme yok, tarayıcı kartı araçta "PARKTA" etiketi kalktı. Eski "araç klavyesi yalnız parkta" kısıtı artık geçerli değil.

**Why:** Kullanıcının kendi kararı (yandan yüklenen APK, Play politikası söz konusu değil). Güvenlik riskini bir kez not ettim.
**How to apply:** Yeni yazı kutularında da araçta klavyeyi hız kontrolü olmadan aç; geri almak için DRIVING=false. İlgili: Mola listesi.

27 Aralık 2026: kullanıcı "Sürüş güvenliği istenirse açılabilsin, ayar koy ama varsayılan kapalı olsun" dedi. Ayarlar → Araç → "Sürüş güvenliği" (YoldaSafe, v2-427): açıksa sürerken video, site ve klavye kapanır, ses sürer. DRIVING sabiti kalktı. **Varsayılanı açık yapma; kapalıyken sürüşte hiçbir kısıt olmasın.**
