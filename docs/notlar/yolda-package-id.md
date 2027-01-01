# yolda-package-id

> Yolda V2 package id changed to com.yolda.auto in v2-343 (was me.aap.fermata.auto.yoldav2); user wants no visible "Fermata" anywhere

On 2026-12-18 the user complained that the app still showed "Fermata" ("tamamen dönüştür demiştim"). v2-343 (79aed39) made these changes:
- Rewrote About and the other visible texts as Yolda.
- Changed the package id to `com.yolda.auto` (APP_ID default `com.yolda`, APP_ID_SFX empty). The debug build is `com.yolda.auto.debug`, used in android-tests.sh.
- Kept a single credit line in About ("Andrey Pavlenko'nun açık kaynak çalışması temel alınmıştır (GPLv3)") because of the GPL.

The user accepted a one-time reinstall: settings and Android Auto setup are lost.

**Why:** the user wants the app fully rebranded. The test `metinlerdeFermataAdiYok` guards the visible strings.

**How to apply:** never add user-visible "Fermata" text. Leave internal identifiers alone: Java package `me.aap.fermata`, class names, JS interface "Fermata", and the user-agent. Reinstalling must use the method in [yolda-aa-install-source](yolda-aa-install-source.md).
